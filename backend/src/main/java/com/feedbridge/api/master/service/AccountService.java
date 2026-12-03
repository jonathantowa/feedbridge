package com.feedbridge.api.master.service;

import com.feedbridge.api.auth.dto.AccountsDTO;
import com.feedbridge.api.auth.entity.Account;
import com.feedbridge.api.auth.entity.Business;
import com.feedbridge.api.auth.repository.AccountRepository;
import com.feedbridge.api.auth.repository.BusinessRepository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/*
 * 계정 CRUD와 계정 생성·수정 규칙을 처리하는 Service이다.
 *
 * DTO를 받아 검증하고, Entity의 Lombok setter로 값을 입력한 뒤
 * Repository를 통해 DB에 저장한다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - findAll(): 전체조회·검색
 * - create(): 계정 등록과 비밀번호 해시
 * - update(): 계정 수정과 선택적 비밀번호 변경
 * - deactivate()·delete(): 비활성화와 실제 삭제
 * - getAccount()·findBusiness()·validateRoleBusiness()·toDTO(): 보조 처리
 */
@Service
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;
    private final BusinessRepository businessRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(
            AccountRepository accountRepository,
            BusinessRepository businessRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.accountRepository = accountRepository;
        this.businessRepository = businessRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /*
     * 조건에 맞는 계정을 전체 조회한다.
     *
     * 입력:
     * - loginId: 로그인 아이디 검색어
     * - role: 권한 검색 조건
     * - businessId: 사업자 검색 조건
     * - isActive: 활성 상태 검색 조건
     *
     * 처리:
     * 1. Repository에서 전체 계정을 조회한다.
     * 2. 전달된 검색 조건이 있는 경우 Stream으로 필터링한다.
     * 3. Entity를 AccountsDTO로 변환한다.
     *
     * 반환:
     * - 검색 조건에 일치하는 계정 DTO 목록
     */
    public List<AccountsDTO> findAll(
            String loginId,
            String role,
            Long businessId,
            String isActive
    ) {
        return accountRepository.findAll().stream()
                .filter(account ->
                        loginId == null
                                || account.getLoginId().contains(loginId)
                )
                .filter(account ->
                        role == null
                                || account.getRole().equals(role)
                )
                .filter(account ->
                        businessId == null
                                || (
                                account.getBusiness() != null
                                        && businessId.equals(
                                        account.getBusiness().getBusinessId()
                                )
                        )
                )
                .filter(account ->
                        isActive == null
                                || account.getIsActive().equals(isActive)
                )
                .map(this::toDTO)
                .toList();
    }

    /*
     * accountId로 계정 한 건을 조회한다.
     *
     * 반환:
     * - 조회한 Account를 AccountsDTO로 변환한 결과
     */
    public AccountsDTO findById(Long accountId) {
        return toDTO(getAccount(accountId));
    }
    // 직접 API 요청에도 ID와 새 비밀번호의 형식을 검사한다.
    private void validateCredentials(String id, String password, boolean required) {
        if (id == null || !id.matches("[A-Za-z0-9]{4,20}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "로그인 ID는 영문과 숫자 4~20자로 입력해 주세요.");
        }
        if ((required || (password != null && !password.isBlank()))
                && (password == null || !password.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{8,30}$"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "비밀번호는 영문·숫자·특수문자를 포함해 8~30자로 입력해 주세요.");
        }
    }

    /*
     * 새 계정을 생성한다.
     *
     * 입력:
     * - request: 로그인 아이디, 평문 비밀번호, 권한, 사업자 ID를 담은 DTO
     *
     * 처리:
     * 1. 로그인 아이디 중복 여부를 확인한다.
     * 2. 사업자 ID가 있으면 연결할 Business를 조회한다.
     * 3. 권한과 사업자 연결이 올바른지 검사한다.
     * 4. 평문 비밀번호를 해시로 변환한다.
     * 5. Account 객체를 만들고 setter로 값을 입력한다.
     * 6. 새 계정의 활성 상태를 Y로 설정한다.
     * 7. 생성 시각을 저장한 뒤 Repository로 DB에 저장한다.
     *
     * 반환:
     * - 저장된 계정을 AccountsDTO로 변환한 결과
     *
     * 검증 이유:
     * - 같은 로그인 아이디는 중복 생성할 수 없다.
     * - MASTER 계정은 사업자에 소속될 수 없다.
     * - BUSINESS 계정은 반드시 사업자에 소속되어야 한다.
     * - 평문 비밀번호는 DB에 저장하면 안 된다.
     */
    @Transactional
    public AccountsDTO create(AccountsDTO request) {
        validateCredentials(request.getLoginId(), request.getPasswordHash(), true);
        if (accountRepository.existsByLoginId(request.getLoginId())) {
            throw new IllegalStateException("로그인 ID가 이미 존재합니다.");
        }

        Business business = findBusiness(request.getBusinessId());
        validateRoleBusiness(request.getRole(), business);

        // Entity 생성 후 Service에서 각 필드를 직접 입력
        Account account = new Account();

        account.setBusiness(business);
        account.setLoginId(request.getLoginId());

        // request의 비밀번호를 해시로 변환한 값만 Entity에 저장
        account.setPasswordHash(
                passwordEncoder.encode(request.getPasswordHash())
        );

        account.setRole(request.getRole());
        account.setIsActive("Y");
        account.setCreatedAt(LocalDateTime.now());

        return toDTO(accountRepository.save(account));
    }

    /*
     * 기존 계정 정보를 수정한다.
     *
     * 입력:
     * - accountId: 수정할 계정 ID
     * - request: 수정할 로그인 아이디, 비밀번호, 권한, 사업자, 상태
     *
     * 처리:
     * 1. 수정할 계정을 조회한다.
     * 2. 자기 자신을 제외하고 로그인 아이디 중복 여부를 확인한다.
     * 3. 요청 사업자를 조회하고 권한·사업자 연결을 검사한다.
     * 4. 비밀번호가 입력된 경우에만 해시로 변환한다.
     * 5. setter로 계정 정보를 수정한다.
     * 6. 수정 시각을 현재 시각으로 저장한다.
     *
     * 반환:
     * - 수정된 계정을 AccountsDTO로 변환한 결과
     *
     * 검증 이유:
     * - 수정 화면에서 비밀번호를 비워 두면 기존 비밀번호를 유지해야 한다.
     * - 수정 대상 본인의 기존 로그인 아이디는 중복으로 판단하면 안 된다.
     */
    @Transactional
    public AccountsDTO update(Long accountId, AccountsDTO request) {
        validateCredentials(request.getLoginId(), request.getPasswordHash(), false);
        Account account = getAccount(accountId);

        if (accountRepository.existsByLoginIdAndAccountIdNot(
                request.getLoginId(),
                accountId
        )) {
            throw new IllegalStateException("로그인 ID가 이미 존재합니다.");
        }

        Business business = findBusiness(request.getBusinessId());
        validateRoleBusiness(request.getRole(), business);

        String passwordHash = request.getPasswordHash();

        // 새 비밀번호가 입력된 경우에만 해시로 변환
        if (passwordHash != null && !passwordHash.isBlank()) {
            passwordHash = passwordEncoder.encode(passwordHash);
        }

        account.setBusiness(business);
        account.setLoginId(request.getLoginId());

        // 비밀번호가 비어 있으면 기존 DB 해시를 유지
        if (passwordHash != null && !passwordHash.isBlank()) {
            account.setPasswordHash(passwordHash);
        }

        account.setRole(request.getRole());
        account.setIsActive(request.getIsActive());
        account.setUpdatedAt(LocalDateTime.now());

        /*
         * @Transactional 환경에서 조회한 Entity는 영속 상태이다.
         * 메서드가 종료될 때 변경 내용을 JPA가 자동으로 DB에 반영한다.
         */
        return toDTO(account);
    }

    /*
     * 계정을 실제 삭제하지 않고 비활성 상태로 변경한다.
     *
     * 입력:
     * - accountId: 비활성화할 계정 ID
     *
     * 처리:
     * 1. 계정을 조회한다.
     * 2. isActive 값을 N으로 변경한다.
     * 3. 수정 시각을 현재 시각으로 저장한다.
     *
     * 반환:
     * - 비활성화된 계정을 AccountsDTO로 변환한 결과
     *
     * 검증 이유:
     * - 계정 이력과 다른 데이터의 연결 관계를 유지할 수 있다.
     * - SecurityConfig가 비활성 계정의 기존 세션도 차단한다.
     */
    @Transactional
    public AccountsDTO deactivate(Long accountId) {
        Account account = getAccount(accountId);

        account.setIsActive("N");
        account.setUpdatedAt(LocalDateTime.now());

        return toDTO(account);
    }

    /*
     * 계정을 DB에서 실제 삭제한다.
     *
     * 입력:
     * - accountId: 삭제할 계정 ID
     * - requesterLoginId: 현재 로그인한 요청자 아이디
     *
     * 처리:
     * 1. 삭제할 계정을 조회한다.
     * 2. 요청자 본인 계정인지 확인한다.
     * 3. 마지막 활성 MASTER 계정인지 확인한다.
     * 4. 조건을 통과하면 Repository로 실제 삭제한다.
     * 5. flush()로 삭제 SQL을 즉시 실행한다.
     *
     * 검증 이유:
     * - 현재 로그인한 계정을 삭제하면 세션과 관리 권한이 불안정해질 수 있다.
     * - 마지막 활성 MASTER 계정이 삭제되면 시스템 관리가 불가능해진다.
     */
    @Transactional
    public void delete(Long accountId, String requesterLoginId) {
        Account account = accountRepository.findByAccountId(accountId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "계정을 찾을 수 없습니다."
                        )
                );

        if (account.getLoginId().equals(requesterLoginId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "현재 로그인한 계정은 삭제할 수 없습니다."
            );
        }

        if ("MASTER".equals(account.getRole())
                && "Y".equals(account.getIsActive())
                && accountRepository.countByRoleAndIsActive(
                "MASTER",
                "Y"
        ) <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "마지막 활성 마스터 계정은 삭제할 수 없습니다."
            );
        }

        accountRepository.delete(account);

        // 삭제 제약조건 오류 등을 현재 메서드 안에서 확인하기 위해 즉시 반영
        accountRepository.flush();
    }

    /*
     * accountId로 Account Entity를 조회한다.
     *
     * 반환:
     * - 조회한 Account Entity
     *
     * 검증 이유:
     * - 없는 계정을 수정·비활성화·조회하지 못하게 한다.
     */
    private Account getAccount(Long accountId) {
        return accountRepository.findByAccountId(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException("계정을 찾을 수 없습니다.")
                );
    }

    /*
     * businessId로 Business Entity를 조회한다.
     *
     * businessId가 null이면 사업자 연결이 없는 MASTER 계정으로 처리한다.
     */
    private Business findBusiness(Long businessId) {
        if (businessId == null) {
            return null;
        }

        return businessRepository.findByBusinessId(businessId)
                .orElseThrow(() ->
                        new IllegalArgumentException("소속 사업자를 찾을 수 없습니다.")
                );
    }

    /*
     * 계정 권한과 사업자 연결이 올바른지 검사한다.
     *
     * MASTER: 사업자 연결 불가
     * BUSINESS: 사업자 연결 필수
     */
    private void validateRoleBusiness(String role, Business business) {
        if ("MASTER".equals(role) && business != null) {
            throw new IllegalArgumentException(
                    "MASTER 계정은 사업자에 소속될 수 없습니다."
            );
        }

        if ("BUSINESS".equals(role) && business == null) {
            throw new IllegalArgumentException(
                    "BUSINESS 계정은 사업자 소속이 필요합니다."
            );
        }
    }

    /*
     * Account Entity를 API 응답용 AccountsDTO로 변환한다.
     *
     * 현재 코드에서는 passwordHash도 DTO에 포함한다.
     * 실제 운영 환경에서는 비밀번호 해시가 응답으로 노출되지 않도록
     * 요청 DTO와 응답 DTO를 분리하는 것이 더 안전하다.
     */
    private AccountsDTO toDTO(Account account) {
        return new AccountsDTO(
                account.getAccountId(),
                account.getBusiness() == null
                        ? null
                        : account.getBusiness().getBusinessId(),
                account.getLoginId(),
                account.getPasswordHash(),
                account.getRole(),
                account.getIsActive(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
