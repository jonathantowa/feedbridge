package com.feedbridge.api.master.service;

import com.feedbridge.api.auth.dto.BusinessesDTO;
import com.feedbridge.api.auth.entity.Business;
import com.feedbridge.api.auth.repository.AccountRepository;
import com.feedbridge.api.auth.repository.BusinessRepository;
import com.feedbridge.api.farm.repository.FarmRepository;
import com.feedbridge.api.product.repository.ProductRepository;
import com.feedbridge.api.supplier.repository.SupplierRepository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/*
 * 사업자 CRUD와 사업자 삭제 전 연결 데이터 검증을 처리하는 Service이다.
 *
 * DTO를 받아 Service에서 검증한 뒤,
 * Business Entity의 Lombok setter로 값을 입력·수정한다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - findAll(): 사업자 전체조회와 검색
 * - create()·update(): 사업자번호 중복 검증과 저장
 * - deactivate()·delete(): 비활성화와 연결 데이터 확인 후 실제 삭제
 * - getBusiness()·toDTO(): 공통 조회·응답 변환
 */
@Service
@Transactional(readOnly = true)
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final AccountRepository accountRepository;
    private final FarmRepository farmRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public BusinessService(
            BusinessRepository businessRepository,
            AccountRepository accountRepository,
            FarmRepository farmRepository,
            SupplierRepository supplierRepository,
            ProductRepository productRepository
    ) {
        this.businessRepository = businessRepository;
        this.accountRepository = accountRepository;
        this.farmRepository = farmRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    /*
     * 검색 조건에 맞는 사업자를 전체 조회한다.
     *
     * 입력:
     * - businessNumber: 사업자번호 검색어
     * - businessName: 사업자명 검색어
     * - contactNumber: 연락처 검색어
     *
     * 처리:
     * 1. 전체 사업자를 조회한다.
     * 2. 전달된 검색 조건이 있는 경우 Stream으로 필터링한다.
     * 3. Business Entity를 BusinessesDTO로 변환한다.
     *
     * 반환:
     * - 검색 조건에 맞는 사업자 DTO 목록
     */
    public List<BusinessesDTO> findAll(
            String businessNumber,
            String businessName,
            String contactNumber
    ) {
        return businessRepository.findAll().stream()
                .filter(business ->
                        businessNumber == null
                                || business.getBusinessNumber()
                                .contains(businessNumber)
                )
                .filter(business ->
                        businessName == null
                                || business.getBusinessName()
                                .contains(businessName)
                )
                .filter(business ->
                        contactNumber == null
                                || (
                                business.getContactNumber() != null
                                        && business.getContactNumber()
                                        .contains(contactNumber)
                        )
                )
                .map(this::toDTO)
                .toList();
    }

    /*
     * businessId로 사업자 한 건을 조회한다.
     *
     * 반환:
     * - 조회한 사업자를 BusinessesDTO로 변환한 결과
     */
    public BusinessesDTO findById(Long businessId) {
        return toDTO(getBusiness(businessId));
    }

    /*
     * 새 사업자를 등록한다.
     *
     * 입력:
     * - request: 사업자번호, 사업자명, 연락처, 주소를 담은 DTO
     *
     * 처리:
     * 1. 사업자번호 중복 여부를 확인한다.
     * 2. Business 객체를 생성한다.
     * 3. Lombok setter로 사업자 정보를 입력한다.
     * 4. 새 사업자의 상태를 Y로 설정한다.
     * 5. 생성 시각을 저장한다.
     * 6. Repository를 통해 DB에 저장한다.
     *
     * 반환:
     * - 저장된 사업자를 BusinessesDTO로 변환한 결과
     *
     * 검증 이유:
     * - 같은 사업자등록번호를 가진 사업자가 중복 등록되면 안 된다.
     */
    @Transactional
    public BusinessesDTO create(BusinessesDTO request) {
        if (businessRepository.existsByBusinessNumber(
                request.getBusinessNumber()
        )) {
            throw new IllegalStateException("사업자번호가 이미 존재합니다.");
        }

        // Entity 생성 후 Service에서 setter로 각 필드 입력
        Business business = new Business();

        business.setBusinessNumber(request.getBusinessNumber());
        business.setBusinessName(request.getBusinessName());
        business.setContactNumber(request.getContactNumber());
        business.setAddress(request.getAddress());
        business.setIsActive("Y");
        business.setCreatedAt(LocalDateTime.now());

        return toDTO(businessRepository.save(business));
    }

    /*
     * 기존 사업자 정보를 수정한다.
     *
     * 입력:
     * - businessId: 수정할 사업자 ID
     * - request: 수정할 사업자 정보
     *
     * 처리:
     * 1. 수정할 사업자를 조회한다.
     * 2. 자기 자신을 제외하고 사업자번호 중복 여부를 확인한다.
     * 3. setter로 사업자 정보를 수정한다.
     * 4. 수정 시각을 현재 시각으로 저장한다.
     *
     * 반환:
     * - 수정된 사업자를 BusinessesDTO로 변환한 결과
     *
     * 검증 이유:
     * - 수정 대상 사업자가 자신의 기존 사업자번호를 유지하는 것은 허용해야 한다.
     */
    @Transactional
    public BusinessesDTO update(Long businessId, BusinessesDTO request) {
        Business business = getBusiness(businessId);

        if (businessRepository.existsByBusinessNumberAndBusinessIdNot(
                request.getBusinessNumber(),
                businessId
        )) {
            throw new IllegalStateException("사업자번호가 이미 존재합니다.");
        }

        business.setBusinessNumber(request.getBusinessNumber());
        business.setBusinessName(request.getBusinessName());
        business.setContactNumber(request.getContactNumber());
        business.setAddress(request.getAddress());
        business.setIsActive(request.getIsActive());
        business.setUpdatedAt(LocalDateTime.now());

        /*
         * @Transactional 안에서 조회한 Entity는 영속 상태이다.
         * 메서드가 끝날 때 JPA가 변경된 필드를 DB에 반영한다.
         */
        return toDTO(business);
    }

    /*
     * 사업자를 실제 삭제하지 않고 비활성 상태로 변경한다.
     *
     * 입력:
     * - businessId: 비활성화할 사업자 ID
     *
     * 처리:
     * 1. 사업자를 조회한다.
     * 2. isActive 값을 N으로 변경한다.
     * 3. 수정 시각을 저장한다.
     *
     * 반환:
     * - 비활성화된 사업자의 DTO
     *
     * 검증 이유:
     * - 사업자와 연결된 계정·농가·공급업체·상품 이력을 유지할 수 있다.
     * - 비활성 사업자에 속한 BUSINESS 계정의 로그인도 차단된다.
     */
    @Transactional
    public BusinessesDTO deactivate(Long businessId) {
        Business business = getBusiness(businessId);

        business.setIsActive("N");
        business.setUpdatedAt(LocalDateTime.now());

        return toDTO(business);
    }

    /*
     * 사업자를 DB에서 실제 삭제한다.
     *
     * 입력:
     * - businessId: 삭제할 사업자 ID
     *
     * 처리:
     * 1. 삭제할 사업자를 조회한다.
     * 2. 연결된 계정·농가·공급업체·상품이 있는지 확인한다.
     * 3. 연결 데이터가 없을 때만 실제 삭제한다.
     * 4. flush()로 삭제 SQL을 즉시 실행한다.
     *
     * 검증 이유:
     * - 연결된 데이터가 있는 사업자를 삭제하면 외래키 관계가 깨질 수 있다.
     */
    @Transactional
    public void delete(Long businessId) {
        Business business = businessRepository.findByBusinessId(businessId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "사업자를 찾을 수 없습니다."
                        )
                );

        /*
         * @Query를 사용하지 않고 ProductRepository의 JPA 파생 쿼리 메서드로
         * 연결 상품 존재 여부를 확인한다.
         */
        if (accountRepository.existsByBusinessBusinessId(businessId)
                || farmRepository.existsByBusinessBusinessId(businessId)
                || supplierRepository.existsByBusinessBusinessId(businessId)
                || productRepository.existsByBusinessId(businessId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "연결된 계정 또는 업무 데이터가 있어 사업자를 삭제할 수 없습니다."
            );
        }

        try {
            businessRepository.delete(business);

            // 삭제 제약조건 오류를 현재 메서드에서 확인하기 위해 즉시 반영
            businessRepository.flush();

        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "연결된 데이터가 있어 사업자를 삭제할 수 없습니다.",
                    exception
            );
        }
    }

    /*
     * businessId로 Business Entity를 조회한다.
     *
     * 반환:
     * - 조회한 Business Entity
     *
     * 검증 이유:
     * - 없는 사업자를 수정·비활성화·삭제하지 못하게 한다.
     */
    private Business getBusiness(Long businessId) {
        return businessRepository.findByBusinessId(businessId)
                .orElseThrow(() ->
                        new IllegalArgumentException("사업자를 찾을 수 없습니다.")
                );
    }

    /*
     * Business Entity를 API 응답용 BusinessesDTO로 변환한다.
     */
    private BusinessesDTO toDTO(Business business) {
        return new BusinessesDTO(
                business.getBusinessId(),
                business.getBusinessNumber(),
                business.getBusinessName(),
                business.getContactNumber(),
                business.getAddress(),
                business.getIsActive(),
                business.getCreatedAt(),
                business.getUpdatedAt()
        );
    }
}
