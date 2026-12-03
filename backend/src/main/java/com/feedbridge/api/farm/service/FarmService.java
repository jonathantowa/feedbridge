package com.feedbridge.api.farm.service;
/*
 * 농가 CRUD와 로그인 사업자의 농가 소유권 검증을 처리하는 Service이다.
 * 주요 흐름: Controller → 현재 사업자 확인 → 농가 소유권 확인 → Repository → DTO 변환
 */

import com.feedbridge.api.auth.entity.Account;
import com.feedbridge.api.auth.entity.Business;
import com.feedbridge.api.auth.repository.AccountRepository;
import com.feedbridge.api.auth.repository.BusinessRepository;
import com.feedbridge.api.farm.dto.FarmsDTO;
import com.feedbridge.api.farm.entity.Farm;
import com.feedbridge.api.farm.repository.FarmDailyConsumptionRepository;
import com.feedbridge.api.farm.repository.FarmFeedProfileRepository;
import com.feedbridge.api.farm.repository.FarmRepository;
import com.feedbridge.api.order.repository.OrderRepository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/*
 * 농가 CRUD와 사업자 소유권 검증을 처리하는 Service이다.
 *
 * BUSINESS 권한 사용자는 자신의 사업자에 소속된 농가만 조회·수정·삭제할 수 있다.
 * MASTER 권한 사용자는 요청 사업자 ID를 기준으로 농가를 관리할 수 있다.
 */
@Service
@Transactional(readOnly = true)
public class FarmService {

    private final FarmRepository farmRepository;
    private final FarmFeedProfileRepository farmFeedProfileRepository;
    private final FarmDailyConsumptionRepository farmDailyConsumptionRepository;
    private final OrderRepository orderRepository;
    private final AccountRepository accountRepository;
    private final BusinessRepository businessRepository;

    public FarmService(
            FarmRepository farmRepository,
            FarmFeedProfileRepository farmFeedProfileRepository,
            FarmDailyConsumptionRepository farmDailyConsumptionRepository,
            OrderRepository orderRepository,
            AccountRepository accountRepository,
            BusinessRepository businessRepository
    ) {
        this.farmRepository = farmRepository;
        this.farmFeedProfileRepository = farmFeedProfileRepository;
        this.farmDailyConsumptionRepository = farmDailyConsumptionRepository;
        this.orderRepository = orderRepository;
        this.accountRepository = accountRepository;
        this.businessRepository = businessRepository;
    }

    /*
     * 권한과 검색 조건에 맞는 농가를 전체 조회한다.
     *
     * 입력:
     * - loginId: 현재 로그인 사용자 아이디
     * - role: 현재 로그인 사용자 권한
     * - farmName: 농가명 검색어
     * - contactNumber: 연락처 검색어
     * - isActive: 활성 상태 검색 조건
     *
     * 처리:
     * 1. BUSINESS 권한이면 현재 사용자의 사업자 농가만 조회한다.
     * 2. 그 외 권한이면 전체 농가를 조회한다.
     * 3. 전달된 검색 조건이 있으면 Stream으로 필터링한다.
     * 4. Farm Entity를 FarmsDTO로 변환한다.
     *
     * 반환:
     * - 권한과 검색 조건에 맞는 농가 DTO 목록
     *
     * 검증 이유:
     * - BUSINESS 사용자가 다른 사업자의 농가 목록을 조회하면 안 된다.
     */
    public List<FarmsDTO> findAll(
            String loginId,
            String role,
            String farmName,
            String contactNumber,
            String isActive
    ) {
        List<Farm> farms = "BUSINESS".equals(role)
                ? farmRepository.findAllByBusinessBusinessId(
                currentBusiness(loginId).getBusinessId()
        )
                : farmRepository.findAll();

        return farms.stream()
                .filter(farm ->
                        farmName == null
                                || farm.getFarmName().contains(farmName)
                )
                .filter(farm ->
                        contactNumber == null
                                || (
                                farm.getContactNumber() != null
                                        && farm.getContactNumber()
                                        .contains(contactNumber)
                        )
                )
                .filter(farm ->
                        isActive == null
                                || farm.getIsActive().equals(isActive)
                )
                .map(this::toDTO)
                .toList();
    }

    /*
     * farmId로 농가 한 건을 조회한다.
     *
     * 입력:
     * - farmId: 조회할 농가 ID
     * - loginId: 현재 로그인 사용자 아이디
     * - role: 현재 로그인 사용자 권한
     *
     * 처리:
     * 1. 농가를 조회한다.
     * 2. 해당 농가에 접근할 권한이 있는지 확인한다.
     * 3. Farm Entity를 FarmsDTO로 변환한다.
     *
     * 반환:
     * - 조회한 농가 DTO
     */
    public FarmsDTO findById(
            Long farmId,
            String loginId,
            String role
    ) {
        Farm farm = get(farmId);

        checkOwnership(farm, loginId, role);

        return toDTO(farm);
    }

    /*
     * 새 농가를 등록한다.
     *
     * 입력:
     * - request: 농가명, 연락처, 주소, 납품 소요일, 사업자 ID를 담은 DTO
     * - loginId: 현재 로그인 사용자 아이디
     * - role: 현재 로그인 사용자 권한
     *
     * 처리:
     * 1. 권한과 요청 사업자 ID를 기준으로 소속 사업자를 결정한다.
     * 2. Farm 객체를 생성한다.
     * 3. setter로 농가 정보를 입력한다.
     * 4. 납품 소요일이 없으면 0일로 처리한다.
     * 5. 활성 상태를 Y로 설정한다.
     * 6. 생성 시각을 저장한다.
     * 7. Repository를 통해 DB에 저장한다.
     *
     * 반환:
     * - 저장된 농가 DTO
     *
     * 검증 이유:
     * - BUSINESS 사용자는 요청 사업자 ID와 관계없이 자신의 사업자에만 농가를 등록해야 한다.
     */
    @Transactional
    public FarmsDTO create(
            FarmsDTO request,
            String loginId,
            String role
    ) {
        Business business = resolveBusiness(
                request.getBusinessId(),
                loginId,
                role
        );

        Farm farm = new Farm();

        farm.setBusiness(business);
        farm.setFarmName(request.getFarmName());
        farm.setContactNumber(request.getContactNumber());
        farm.setAddress(request.getAddress());
        farm.setDeliveryLeadDays(
                request.getDeliveryLeadDays() == null
                        ? 0
                        : request.getDeliveryLeadDays()
        );
        farm.setIsActive("Y");
        farm.setCreatedAt(LocalDateTime.now());

        return toDTO(farmRepository.save(farm));
    }

    /*
     * 기존 농가 정보를 수정한다.
     *
     * 입력:
     * - farmId: 수정할 농가 ID
     * - request: 수정할 농가 정보
     * - loginId: 현재 로그인 사용자 아이디
     * - role: 현재 로그인 사용자 권한
     *
     * 처리:
     * 1. 수정할 농가를 조회한다.
     * 2. 해당 농가에 접근할 권한이 있는지 확인한다.
     * 3. setter로 농가 기본 정보를 수정한다.
     * 4. 납품 소요일이 없으면 0일로 처리한다.
     * 5. 수정 시각을 현재 시각으로 저장한다.
     *
     * 반환:
     * - 수정된 농가 DTO
     *
     * 검증 이유:
     * - BUSINESS 사용자가 다른 사업자의 농가 정보를 수정하면 안 된다.
     */
    @Transactional
    public FarmsDTO update(
            Long farmId,
            FarmsDTO request,
            String loginId,
            String role
    ) {
        Farm farm = get(farmId);

        checkOwnership(farm, loginId, role);

        farm.setFarmName(request.getFarmName());
        farm.setContactNumber(request.getContactNumber());
        farm.setAddress(request.getAddress());
        farm.setDeliveryLeadDays(
                request.getDeliveryLeadDays() == null
                        ? 0
                        : request.getDeliveryLeadDays()
        );
        farm.setIsActive(request.getIsActive());
        farm.setUpdatedAt(LocalDateTime.now());

        /*
         * @Transactional 안에서 조회한 Entity는 영속 상태이다.
         * 메서드가 종료될 때 JPA가 변경된 값을 DB에 반영한다.
         */
        return toDTO(farm);
    }

    /*
     * 농가를 실제 삭제하지 않고 비활성 상태로 변경한다.
     *
     * 입력:
     * - farmId: 비활성화할 농가 ID
     * - loginId: 현재 로그인 사용자 아이디
     * - role: 현재 로그인 사용자 권한
     *
     * 처리:
     * 1. 농가를 조회한다.
     * 2. 해당 농가에 접근할 권한이 있는지 확인한다.
     * 3. isActive 값을 N으로 변경한다.
     * 4. 수정 시각을 저장한다.
     *
     * 반환:
     * - 비활성화된 농가 DTO
     *
     * 검증 이유:
     * - 농가와 연결된 보유량·소비량·주문 이력을 유지할 수 있다.
     */
    @Transactional
    public FarmsDTO deactivate(
            Long farmId,
            String loginId,
            String role
    ) {
        Farm farm = get(farmId);

        checkOwnership(farm, loginId, role);

        farm.setIsActive("N");
        farm.setUpdatedAt(LocalDateTime.now());

        return toDTO(farm);
    }

    /*
     * 농가를 DB에서 실제 삭제한다.
     *
     * 입력:
     * - farmId: 삭제할 농가 ID
     * - loginId: 현재 로그인 사용자 아이디
     * - role: 현재 로그인 사용자 권한
     *
     * 처리:
     * 1. 삭제할 농가를 조회한다.
     * 2. 해당 농가에 접근할 권한이 있는지 확인한다.
     * 3. 연결된 사료 보유량·일일 소비량·주문 기록 존재 여부를 확인한다.
     * 4. 연결 기록이 없을 때만 실제 삭제한다.
     * 5. flush()로 삭제 SQL을 즉시 실행한다.
     *
     * 검증 이유:
     * - 연결된 업무 기록이 있는 농가를 삭제하면 외래키 관계가 깨질 수 있다.
     */
    @Transactional
    public void delete(
            Long farmId,
            String loginId,
            String role
    ) {
        Farm farm = farmRepository.findByFarmId(farmId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "농가를 찾을 수 없습니다."
                        )
                );

        checkOwnership(farm, loginId, role);

        if (farmFeedProfileRepository.countByFarmFarmId(farmId) > 0
                || farmDailyConsumptionRepository.countByFarmFarmId(farmId) > 0
                || orderRepository.countByFarmFarmId(farmId) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "연결된 업무 기록이 있어 농가를 삭제할 수 없습니다."
            );
        }

        try {
            farmRepository.delete(farm);

            // 외래키 제약조건 오류를 현재 메서드에서 확인하기 위해 즉시 반영
            farmRepository.flush();

        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "연결된 데이터가 있어 농가를 삭제할 수 없습니다.",
                    exception
            );
        }
    }

    /*
     * farmId로 Farm Entity를 조회한다.
     *
     * 반환:
     * - 조회한 Farm Entity
     *
     * 검증 이유:
     * - 없는 농가를 조회·수정·비활성화하지 못하게 한다.
     */
    private Farm get(Long farmId) {
        return farmRepository.findByFarmId(farmId)
                .orElseThrow(() ->
                        new IllegalArgumentException("농가를 찾을 수 없습니다.")
                );
    }

    /*
     * 현재 로그인 사용자가 소속된 사업자를 조회한다.
     *
     * 입력:
     * - loginId: 현재 로그인 사용자 아이디
     *
     * 반환:
     * - 계정에 연결된 Business Entity
     *
     * 검증 이유:
     * - BUSINESS 권한 사용자는 소속 사업자가 반드시 있어야 한다.
     */
    private Business currentBusiness(String loginId) {
        Account account = accountRepository.findByLoginId(loginId)
                .orElseThrow(() ->
                        new IllegalStateException("계정을 찾을 수 없습니다.")
                );

        if (account.getBusiness() == null) {
            throw new IllegalStateException("사업자 소속 계정이 아닙니다.");
        }

        return account.getBusiness();
    }

    /*
     * 농가 등록에 사용할 사업자를 결정한다.
     *
     * 처리:
     * - BUSINESS 권한이면 요청 businessId를 사용하지 않고 현재 사용자의 사업자를 반환한다.
     * - MASTER 권한이면 요청 businessId로 사업자를 조회한다.
     *
     * 검증 이유:
     * - BUSINESS 사용자가 다른 사업자 ID를 전달해 타 사업자 농가를 만들면 안 된다.
     */
    private Business resolveBusiness(
            Long requestedId,
            String loginId,
            String role
    ) {
        if ("BUSINESS".equals(role)) {
            return currentBusiness(loginId);
        }

        if (requestedId == null) {
            throw new IllegalArgumentException("사업자 ID가 필요합니다.");
        }

        return businessRepository.findByBusinessId(requestedId)
                .orElseThrow(() ->
                        new IllegalArgumentException("사업자를 찾을 수 없습니다.")
                );
    }

    /*
     * BUSINESS 권한 사용자의 농가 소유권을 검사한다.
     *
     * MASTER 권한은 전체 사업자의 농가를 관리할 수 있으므로 이 조건을 통과한다.
     *
     * 검증 이유:
     * - URL의 farmId만 변경해 다른 사업자의 농가에 접근하는 것을 막는다.
     */
    private void checkOwnership(
            Farm farm,
            String loginId,
            String role
    ) {
        if ("BUSINESS".equals(role)
                && !farm.getBusiness().getBusinessId().equals(
                currentBusiness(loginId).getBusinessId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "해당 농가에 접근할 권한이 없습니다."
            );
        }
    }

    /*
     * Farm Entity를 API 응답용 FarmsDTO로 변환한다.
     */
    private FarmsDTO toDTO(Farm farm) {
        return new FarmsDTO(
                farm.getFarmId(),
                farm.getBusiness().getBusinessId(),
                farm.getFarmName(),
                farm.getContactNumber(),
                farm.getAddress(),
                farm.getDeliveryLeadDays(),
                farm.getIsActive(),
                farm.getCreatedAt(),
                farm.getUpdatedAt()
        );
    }
}
