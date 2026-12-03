package com.feedbridge.api.farm.service;
/*
 * 농가별 사료 보유량의 조회·등록·수정·삭제와 농가 소유권 검증을 처리한다.
 * 동일 농가·상품 중복 등록을 막고 Entity를 API 응답 DTO로 변환한다.
 */

import com.feedbridge.api.auth.entity.Account;
import com.feedbridge.api.auth.repository.AccountRepository;
import com.feedbridge.api.farm.dto.FarmFeedProfilesDTO;
import com.feedbridge.api.farm.entity.Farm;
import com.feedbridge.api.farm.entity.FarmFeedProfile;
import com.feedbridge.api.farm.repository.FarmFeedProfileRepository;
import com.feedbridge.api.farm.repository.FarmRepository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/*
 * 농가별 사료 보유량 CRUD와 농가 소유권 검증을 처리하는 Service이다.
 *
 * 보유량은 농가와 상품의 조합으로 관리한다.
 * 같은 농가에 같은 상품의 보유량 기록은 하나만 등록할 수 있다.
 */
@Service
@Transactional(readOnly = true)
public class FarmFeedProfileService {

    private final FarmFeedProfileRepository repository;
    private final FarmRepository farmRepository;
    private final AccountRepository accountRepository;

    public FarmFeedProfileService(
            FarmFeedProfileRepository repository,
            FarmRepository farmRepository,
            AccountRepository accountRepository
    ) {
        this.repository = repository;
        this.farmRepository = farmRepository;
        this.accountRepository = accountRepository;
    }

    /*
     * 특정 농가의 전체 사료 보유량 목록을 조회한다.
     *
     * 입력:
     * - farmId: 조회할 농가 ID
     * - loginId: 현재 로그인 사용자 아이디
     *
     * 처리:
     * 1. 농가가 존재하는지 확인한다.
     * 2. 로그인 사용자가 해당 농가의 사업자에 소속되는지 확인한다.
     * 3. 해당 농가의 보유량 목록을 조회한다.
     * 4. Entity를 DTO로 변환한다.
     *
     * 반환:
     * - 농가의 사료 보유량 DTO 목록
     *
     * 검증 이유:
     * - 다른 사업자의 농가 보유량을 조회하면 안 된다.
     */
    public List<FarmFeedProfilesDTO> findAll(
            Long farmId,
            String loginId
    ) {
        Farm farm = ownedFarm(farmId, loginId);

        return repository.findAllByFarmFarmId(farm.getFarmId())
                .stream()
                .map(this::toDTO)
                .toList();
    }

    /*
     * 특정 농가의 사료 보유량 한 건을 조회한다.
     *
     * 입력:
     * - farmId: URL에서 전달된 농가 ID
     * - profileId: 조회할 보유량 기록 ID
     * - loginId: 현재 로그인 사용자 아이디
     *
     * 처리:
     * 1. profileId로 보유량 기록을 조회한다.
     * 2. 기록이 URL의 farmId에 속하는지 확인한다.
     * 3. 로그인 사용자가 해당 농가에 접근할 권한이 있는지 확인한다.
     *
     * 반환:
     * - 조회한 보유량 DTO
     */
    public FarmFeedProfilesDTO findById(
            Long farmId,
            Long profileId,
            String loginId
    ) {
        FarmFeedProfile profile = get(profileId);

        check(profile.getFarm(), farmId, loginId);

        return toDTO(profile);
    }

    /*
     * 특정 농가의 사료 보유량을 등록한다.
     *
     * 입력:
     * - farmId: URL에서 전달된 농가 ID
     * - request: 상품 ID, 보고 보유량, 보고 시각, 데이터 출처를 담은 DTO
     * - loginId: 현재 로그인 사용자 아이디
     *
     * 처리:
     * 1. 농가 존재 여부와 소유권을 확인한다.
     * 2. 상품 ID와 보유량이 있는지, 보유량이 0 이상인지 확인한다.
     * 3. 같은 농가·상품 조합의 보유량이 이미 있는지 확인한다.
     * 4. FarmFeedProfile 객체를 생성한다.
     * 5. setter로 농가·상품·보유량·보고 시각·출처를 입력한다.
     * 6. 보고 시각이 없으면 현재 시각을 저장한다.
     * 7. Repository를 통해 DB에 저장한다.
     *
     * 반환:
     * - 저장된 보유량 DTO
     *
     * 검증 이유:
     * - 같은 농가와 같은 상품의 보유량 기록이 중복되면
     *   대시보드 보유량 합계가 이중 계산될 수 있다.
     */
    @Transactional
    public FarmFeedProfilesDTO create(
            Long farmId,
            FarmFeedProfilesDTO request,
            String loginId
    ) {
        Farm farm = ownedFarm(farmId, loginId);

        if (request.getProductId() == null
                || request.getReportedStockKg() == null
                || request.getReportedStockKg().signum() < 0) {
            bad("상품과 0 이상인 보유량이 필요합니다.");
        }

        if (repository.existsByFarmFarmIdAndProductId(
                farmId,
                request.getProductId()
        )) {
            conflict("이미 등록된 농가 상품 보유량입니다.");
        }

        FarmFeedProfile profile = new FarmFeedProfile();

        profile.setFarm(farm);
        profile.setProductId(request.getProductId());
        profile.setReportedStockKg(request.getReportedStockKg());
        profile.setReportedAt(
                request.getReportedAt() == null
                        ? LocalDateTime.now()
                        : request.getReportedAt()
        );
        profile.setDataSource(request.getDataSource());

        return toDTO(repository.save(profile));
    }

    /*
     * 기존 사료 보유량 기록을 수정한다.
     *
     * 입력:
     * - farmId: URL에서 전달된 농가 ID
     * - profileId: 수정할 보유량 기록 ID
     * - request: 수정할 보유량, 보고 시각, 데이터 출처를 담은 DTO
     * - loginId: 현재 로그인 사용자 아이디
     *
     * 처리:
     * 1. 수정할 보유량 기록을 조회한다.
     * 2. 농가 소유권을 확인한다.
     * 3. 보유량이 0 이상인지 확인한다.
     * 4. setter로 보유량, 보고 시각, 데이터 출처를 수정한다.
     *
     * 반환:
     * - 수정된 보유량 DTO
     *
     * 검증 이유:
     * - 상품 ID는 수정하지 않는다.
     * - 상품을 바꾸려면 기존 기록을 삭제하고 새 상품 보유량을 등록해야 한다.
     */
    @Transactional
    public FarmFeedProfilesDTO update(
            Long farmId,
            Long profileId,
            FarmFeedProfilesDTO request,
            String loginId
    ) {
        FarmFeedProfile profile = get(profileId);

        check(profile.getFarm(), farmId, loginId);

        if (request.getReportedStockKg() == null
                || request.getReportedStockKg().signum() < 0) {
            bad("보유량은 0 이상이어야 합니다.");
        }

        profile.setReportedStockKg(request.getReportedStockKg());
        profile.setReportedAt(request.getReportedAt());
        profile.setDataSource(request.getDataSource());

        /*
         * @Transactional 안에서 조회한 Entity는 영속 상태이다.
         * 메서드가 종료될 때 JPA가 수정된 필드를 DB에 반영한다.
         */
        return toDTO(profile);
    }

    /*
     * 사료 보유량 기록을 실제 삭제한다.
     *
     * 입력:
     * - farmId: URL에서 전달된 농가 ID
     * - profileId: 삭제할 보유량 기록 ID
     * - loginId: 현재 로그인 사용자 아이디
     *
     * 처리:
     * 1. 삭제할 보유량 기록을 조회한다.
     * 2. 농가 소유권을 확인한다.
     * 3. Repository를 통해 DB에서 삭제한다.
     *
     * 검증 이유:
     * - 보유량 기록은 별도의 비활성 상태 컬럼이 없으므로 실제 삭제 방식이다.
     */
    @Transactional
    public void delete(
            Long farmId,
            Long profileId,
            String loginId
    ) {
        FarmFeedProfile profile = get(profileId);

        check(profile.getFarm(), farmId, loginId);

        repository.delete(profile);
    }

    /*
     * profileId로 보유량 Entity를 조회한다.
     *
     * 반환:
     * - 조회한 FarmFeedProfile Entity
     *
     * 검증 이유:
     * - 존재하지 않는 보유량을 조회·수정·삭제하지 못하게 한다.
     */
    private FarmFeedProfile get(Long profileId) {
        return repository.findById(profileId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "농가 보유량을 찾을 수 없습니다."
                        )
                );
    }

    /*
     * farmId로 농가를 조회하고 현재 로그인 사용자의 소유 농가인지 확인한다.
     *
     * 반환:
     * - 존재하고 접근 권한이 확인된 Farm Entity
     */
    private Farm ownedFarm(Long farmId, String loginId) {
        Farm farm = farmRepository.findByFarmId(farmId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "농가를 찾을 수 없습니다."
                        )
                );

        check(farm, farmId, loginId);

        return farm;
    }

    /*
     * 농가 ID와 로그인 사용자의 사업자 소유권을 확인한다.
     *
     * 처리:
     * 1. loginId로 현재 계정을 조회한다.
     * 2. 계정에 사업자가 연결되어 있는지 확인한다.
     * 3. URL의 farmId와 실제 Farm ID가 일치하는지 확인한다.
     * 4. 농가 사업자와 계정 사업자가 일치하는지 확인한다.
     *
     * 검증 이유:
     * - URL의 farmId만 변경해 다른 사업자의 보유량에 접근하는 것을 막는다.
     */
    private void check(
            Farm farm,
            Long farmId,
            String loginId
    ) {
        Account account = accountRepository.findByLoginId(loginId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "계정을 찾을 수 없습니다."
                        )
                );

        if (!farm.getFarmId().equals(farmId)
                || account.getBusiness() == null
                || !farm.getBusiness().getBusinessId().equals(
                account.getBusiness().getBusinessId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "해당 농가에 접근할 권한이 없습니다."
            );
        }
    }

    /*
     * FarmFeedProfile Entity를 API 응답용 DTO로 변환한다.
     */
    private FarmFeedProfilesDTO toDTO(FarmFeedProfile profile) {
        return new FarmFeedProfilesDTO(
                profile.getProfileId(),
                profile.getFarm().getFarmId(),
                profile.getProductId(),
                profile.getReportedStockKg(),
                profile.getReportedAt(),
                profile.getDataSource()
        );
    }

    // 잘못된 요청값에 대한 400 Bad Request 응답 생성
    private void bad(String message) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

    // 중복 데이터에 대한 409 Conflict 응답 생성
    private void conflict(String message) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                message
        );
    }
}
