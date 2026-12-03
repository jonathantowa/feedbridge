package com.feedbridge.api.farm.service;
/*
 * 농가별 일일 사료 소비량의 조회·등록·수정·삭제를 처리한다.
 * 동일 농가·상품·사용일의 중복 기록을 막고 로그인 사업자의 접근 권한을 확인한다.
 */

import com.feedbridge.api.auth.entity.Account;
import com.feedbridge.api.auth.repository.AccountRepository;
import com.feedbridge.api.farm.dto.FarmDailyConsumptionsDTO;
import com.feedbridge.api.farm.entity.Farm;
import com.feedbridge.api.farm.entity.FarmDailyConsumption;
import com.feedbridge.api.farm.repository.FarmDailyConsumptionRepository;
import com.feedbridge.api.farm.repository.FarmRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/*
 * 농가별 일일 사료 소비량의 조회·입력·수정·삭제를 처리하는 Service 계층이다.
 *
 * 이 클래스의 핵심 책임:
 * - 로그인 사용자가 접근 가능한 농가인지 확인
 * - 소비량 입력값 검증
 * - 동일 농가·상품·사용일의 중복 기록 방지
 * - Entity와 DTO 사이의 변환
 */
@Service
@Transactional(readOnly = true)
public class FarmDailyConsumptionService {

    private final FarmDailyConsumptionRepository repository;
    private final FarmRepository farmRepository;
    private final AccountRepository accountRepository;

    public FarmDailyConsumptionService(
            FarmDailyConsumptionRepository repository,
            FarmRepository farmRepository,
            AccountRepository accountRepository
    ) {
        this.repository = repository;
        this.farmRepository = farmRepository;
        this.accountRepository = accountRepository;
    }

    /*
     * 선택한 농가의 일일 소비량 전체를 사용일 최신순으로 조회한다.
     *
     * 입력:
     * - farmId: 조회할 농가 번호
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. ownedFarm()으로 농가 존재 여부와 소유권을 확인한다.
     * 2. 해당 농가의 소비 기록을 사용일 내림차순으로 조회한다.
     * 3. Entity 목록을 DTO 목록으로 변환한다.
     *
     * 반환:
     * - 일일 소비량 DTO 목록
     */
    public List<FarmDailyConsumptionsDTO> findAll(Long farmId, String loginId) {
        Farm farm = ownedFarm(farmId, loginId);

        return repository.findAllByFarmFarmIdOrderByUsageDateDesc(farm.getFarmId())
                .stream()
                .map(this::toDTO)
                .toList();
    }

    /*
     * 선택한 농가의 소비 기록 한 건을 조회한다.
     *
     * 입력:
     * - farmId: URL에서 전달받은 농가 번호
     * - id: 소비 기록 번호
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 소비 기록 존재 여부를 확인한다.
     * 2. 소비 기록이 URL의 농가와 실제로 연결되었는지 확인한다.
     * 3. 로그인 사용자의 사업자와 농가의 사업자가 같은지 확인한다.
     *
     * 반환:
     * - 소비 기록 DTO
     */
    public FarmDailyConsumptionsDTO findById(Long farmId, Long id, String loginId) {
        FarmDailyConsumption consumption = get(id);

        check(consumption.getFarm(), farmId, loginId);

        return toDTO(consumption);
    }

    /*
     * 농가의 일일 사료 소비 기록을 등록한다.
     *
     * 입력:
     * - farmId: 소비 기록을 등록할 농가 번호
     * - request: 상품 번호, 사용일, 소비량, 데이터 출처
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 농가 접근 권한을 확인한다.
     * 2. 상품 번호·사용일·소비량의 필수 여부와 0 이상 여부를 검사한다.
     * 3. 동일 농가·상품·사용일 기록이 있는지 검사한다.
     * 4. Entity를 생성하고 각 Setter로 값을 설정한다.
     * 5. 저장 후 DTO로 변환한다.
     *
     * 반환:
     * - 저장된 소비 기록 DTO
     *
     * 검증 이유:
     * 같은 농가가 같은 상품을 같은 날짜에 중복 등록하면
     * 실제 소비량보다 크게 집계될 수 있으므로 중복을 막는다.
     */
    @Transactional
    public FarmDailyConsumptionsDTO create(
            Long farmId,
            FarmDailyConsumptionsDTO request,
            String loginId
    ) {
        Farm farm = ownedFarm(farmId, loginId);

        if (request.getProductId() == null
                || request.getUsageDate() == null
                || request.getConsumedKg() == null
                || request.getConsumedKg().signum() < 0) {
            bad("상품·사용일·0 이상인 소비량이 필요합니다.");
        }

        // 실제 소비 이력은 한국 날짜 기준 오늘까지만 등록한다.
        if (request.getUsageDate().isAfter(java.time.LocalDate.now(java.time.ZoneId.of("Asia/Seoul")))) {
            bad("미래 날짜의 실제 소비량은 등록할 수 없습니다.");
        }
        if (repository.existsByFarmFarmIdAndProductIdAndUsageDate(
                farmId,
                request.getProductId(),
                request.getUsageDate()
        )) {
            conflict("같은 농가·상품·사용일 기록이 이미 있습니다.");
        }

        FarmDailyConsumption consumption = new FarmDailyConsumption();

        // URL의 농가를 직접 연결하여 다른 농가로 임의 등록되는 것을 방지한다.
        consumption.setFarm(farm);
        consumption.setProductId(request.getProductId());
        consumption.setUsageDate(request.getUsageDate());
        consumption.setConsumedKg(request.getConsumedKg());
        consumption.setDataSource(request.getDataSource());
        consumption.setCreatedAt(LocalDateTime.now());

        return toDTO(repository.save(consumption));
    }

    /*
     * 기존 소비 기록의 소비량과 데이터 출처를 수정한다.
     *
     * 입력:
     * - farmId: URL에서 전달받은 농가 번호
     * - id: 수정할 소비 기록 번호
     * - request: 수정할 소비량과 데이터 출처
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 소비 기록 존재 여부를 확인한다.
     * 2. 해당 기록이 요청 농가와 로그인 사업자에 속하는지 확인한다.
     * 3. 소비량이 0 이상인지 검사한다.
     * 4. JPA 변경 감지 기능으로 수정 내용을 반영한다.
     *
     * 반환:
     * - 수정된 소비 기록 DTO
     *
     * 참고:
     * 현재 구현은 상품과 사용일은 수정하지 않고,
     * 소비량과 데이터 출처만 수정한다.
     */
    @Transactional
    public FarmDailyConsumptionsDTO update(
            Long farmId,
            Long id,
            FarmDailyConsumptionsDTO request,
            String loginId
    ) {
        FarmDailyConsumption consumption = get(id);

        check(consumption.getFarm(), farmId, loginId);

        if (request.getConsumedKg() == null || request.getConsumedKg().signum() < 0) {
            bad("소비량은 0 이상이어야 합니다.");
        }

        consumption.setConsumedKg(request.getConsumedKg());
        consumption.setDataSource(request.getDataSource());

        return toDTO(consumption);
    }

    /*
     * 소비 기록 한 건을 실제 삭제한다.
     *
     * 입력:
     * - farmId: URL에서 전달받은 농가 번호
     * - id: 삭제할 소비 기록 번호
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 소비 기록 존재 여부를 확인한다.
     * 2. 농가와 사업자 소유권을 확인한다.
     * 3. Repository를 통해 해당 행을 실제 삭제한다.
     *
     * 반환:
     * - 없음
     *
     * 참고:
     * 이 기능은 비활성화가 아니라 실제 DELETE 방식이다.
     */
    @Transactional
    public void delete(Long farmId, Long id, String loginId) {
        FarmDailyConsumption consumption = get(id);

        check(consumption.getFarm(), farmId, loginId);

        repository.delete(consumption);
    }

    /*
     * 소비 기록 번호로 Entity를 조회한다.
     * 존재하지 않으면 404 NOT_FOUND 예외를 발생시킨다.
     */
    private FarmDailyConsumption get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "소비 기록을 찾을 수 없습니다."
                ));
    }

    /*
     * 농가를 조회하고 로그인 사용자가 접근 가능한 농가인지 확인한다.
     */
    private Farm ownedFarm(Long farmId, String loginId) {
        Farm farm = farmRepository.findByFarmId(farmId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "농가를 찾을 수 없습니다."
                ));

        check(farm, farmId, loginId);

        return farm;
    }

    /*
     * 농가 접근 권한을 확인한다.
     *
     * 확인 기준:
     * - 요청한 농가 번호와 실제 농가 번호가 같은지
     * - 로그인 계정이 사업자에 연결되어 있는지
     * - 농가의 사업자와 로그인 계정의 사업자가 같은지
     *
     * 이유:
     * 다른 사업자의 농가 소비량을 조회·수정·삭제하지 못하도록 보호한다.
     */
    private void check(Farm farm, Long farmId, String loginId) {
        Account account = accountRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "계정을 찾을 수 없습니다."
                ));

        if (!farm.getFarmId().equals(farmId)
                || account.getBusiness() == null
                || !farm.getBusiness().getBusinessId()
                .equals(account.getBusiness().getBusinessId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "해당 농가에 접근할 권한이 없습니다."
            );
        }
    }

    /*
     * 소비 기록 Entity를 프론트엔드 응답용 DTO로 변환한다.
     */
    private FarmDailyConsumptionsDTO toDTO(FarmDailyConsumption consumption) {
        return new FarmDailyConsumptionsDTO(
                consumption.getConsumptionId(),
                consumption.getFarm().getFarmId(),
                consumption.getProductId(),
                consumption.getUsageDate(),
                consumption.getConsumedKg(),
                consumption.getDataSource(),
                consumption.getCreatedAt()
        );
    }

    // 잘못된 요청값에는 400 BAD_REQUEST를 반환한다.
    private void bad(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    // 중복 데이터 충돌에는 409 CONFLICT를 반환한다.
    private void conflict(String message) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
