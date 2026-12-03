package com.feedbridge.api.supplier.service;
/*
 * 공급업체와 상품의 연결 CRUD 및 사업자 소유권 검증을 처리하는 Service이다.
 * 등록 시 공급업체·상품의 사업자 소속과 중복 연결 여부를 확인한다.
 */

import com.feedbridge.api.auth.entity.Account;
import com.feedbridge.api.auth.entity.Business;
import com.feedbridge.api.auth.repository.AccountRepository;
import com.feedbridge.api.supplier.dto.SupplierProductsDTO;
import com.feedbridge.api.supplier.entity.Supplier;
import com.feedbridge.api.supplier.entity.SupplierProduct;
import com.feedbridge.api.supplier.repository.SupplierProductRepository;
import com.feedbridge.api.supplier.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/*
 * 공급업체별 상품의 조회·등록·수정·비활성화를 처리하는 Service 계층이다.
 *
 * 핵심 역할:
 * - 로그인 사용자의 사업자 확인
 * - 공급업체가 현재 사업자에 속하는지 확인
 * - 상품이 현재 사업자의 활성 상품인지 확인
 * - 동일 공급업체·상품 중복 연결 방지
 */
@Service
@Transactional(readOnly = true)
public class SupplierProductService {

    private final SupplierProductRepository supplierProductRepository;
    private final SupplierRepository supplierRepository;
    private final AccountRepository accountRepository;

    public SupplierProductService(
            SupplierProductRepository supplierProductRepository,
            SupplierRepository supplierRepository,
            AccountRepository accountRepository
    ) {
        this.supplierProductRepository = supplierProductRepository;
        this.supplierRepository = supplierRepository;
        this.accountRepository = accountRepository;
    }

    /*
     * 로그인 사업자가 관리하는 공급업체별 상품을 전체 조회한다.
     *
     * 입력:
     * - loginId: 현재 로그인한 사용자 아이디
     * - supplierId: 공급업체 번호 검색 조건
     * - productId: 상품 번호 검색 조건
     * - isActive: 활성 상태 검색 조건
     *
     * 처리:
     * 1. 로그인 계정의 사업자 번호를 조회한다.
     * 2. 해당 사업자에 속한 공급업체별 상품만 조회한다.
     * 3. 전달된 검색 조건이 있을 때만 Stream filter로 결과를 제한한다.
     * 4. Entity 목록을 DTO 목록으로 변환한다.
     *
     * 반환:
     * - 검색 조건에 맞는 공급업체별 상품 DTO 목록
     */
    public List<SupplierProductsDTO> findAll(
            String loginId,
            Long supplierId,
            Long productId,
            String isActive
    ) {
        Long businessId = currentBusiness(loginId).getBusinessId();

        return supplierProductRepository.findAllBySupplierBusinessBusinessId(businessId)
                .stream()
                .filter(item ->
                        supplierId == null
                                || item.getSupplier().getSupplierId().equals(supplierId)
                )
                .filter(item ->
                        productId == null
                                || item.getProductId().equals(productId)
                )
                .filter(item ->
                        isActive == null
                                || item.getIsActive().equals(isActive)
                )
                .map(this::toDTO)
                .toList();
    }

    /*
     * 공급업체별 상품 한 건을 조회한다.
     *
     * 입력:
     * - supplierProductId: 공급업체별 상품 연결 번호
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 연결 기록 존재 여부를 확인한다.
     * 2. 연결된 공급업체가 현재 로그인 사업자 소속인지 확인한다.
     * 3. Entity를 DTO로 변환한다.
     *
     * 반환:
     * - 공급업체별 상품 DTO
     */
    public SupplierProductsDTO findById(
            Long supplierProductId,
            String loginId
    ) {
        SupplierProduct item = get(supplierProductId);

        checkOwnership(item, loginId);

        return toDTO(item);
    }

    /*
     * 공급업체와 상품을 연결하여 공급 가능 상품을 등록한다.
     *
     * 입력:
     * - request: 공급업체 번호, 상품 번호, 납품 소요일
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 로그인 계정의 사업자를 확인한다.
     * 2. 선택한 공급업체가 현재 사업자 소속인지 확인한다.
     * 3. 선택한 상품이 현재 사업자의 활성 상품인지 확인한다.
     * 4. 동일 공급업체와 동일 상품의 연결이 있는지 확인한다.
     * 5. Entity를 생성하고 Setter로 값을 설정한 뒤 저장한다.
     *
     * 반환:
     * - 저장된 공급업체별 상품 DTO
     *
     * 검증 이유:
     * 다른 사업자의 공급업체나 상품을 연결하면 사업자별 데이터가 섞일 수 있다.
     * 또한 같은 공급업체와 상품의 중복 연결을 막아야 한다.
     */
    @Transactional
    public SupplierProductsDTO create(
            SupplierProductsDTO request,
            String loginId
    ) {
        Business business = currentBusiness(loginId);

        Supplier supplier = findSupplier(
                request.getSupplierId(),
                business.getBusinessId()
        );

        validateProduct(
                request.getProductId(),
                business.getBusinessId()
        );

        if (supplierProductRepository.existsBySupplierSupplierIdAndProductId(
                supplier.getSupplierId(),
                request.getProductId()
        )) {
            throw new IllegalStateException("이미 등록된 공급업체 상품입니다.");
        }

        SupplierProduct item = new SupplierProduct();

        item.setSupplier(supplier);
        item.setProductId(request.getProductId());
        item.setLeadTimeDays(request.getLeadTimeDays());
        item.setCreatedAt(LocalDateTime.now());

        /*
         * 기존 create() 메서드도 isActive에 값을 직접 설정하지 않았다.
         * 따라서 현재 동작을 유지하기 위해 여기서도 값을 별도로 설정하지 않는다.
         * 실제 초기 활성값은 DB 기본값 또는 화면 입력값 정책을 기준으로 확인해야 한다.
         */

        return toDTO(supplierProductRepository.save(item));
    }

    /*
     * 공급업체별 상품의 납품 소요일과 활성 상태를 수정한다.
     *
     * 입력:
     * - supplierProductId: 수정할 연결 기록 번호
     * - request: 납품 소요일과 활성 상태
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 연결 기록 존재 여부를 확인한다.
     * 2. 현재 로그인 사업자의 데이터인지 확인한다.
     * 3. 납품 소요일과 활성 상태를 변경한다.
     * 4. 수정 시각을 기록한다.
     *
     * 반환:
     * - 수정된 공급업체별 상품 DTO
     */
    @Transactional
    public SupplierProductsDTO update(
            Long supplierProductId,
            SupplierProductsDTO request,
            String loginId
    ) {
        SupplierProduct item = get(supplierProductId);

        checkOwnership(item, loginId);

        item.setLeadTimeDays(request.getLeadTimeDays());
        item.setIsActive(request.getIsActive());
        item.setUpdatedAt(LocalDateTime.now());

        return toDTO(item);
    }

    /*
     * 공급업체별 상품 연결을 비활성화한다.
     *
     * 입력:
     * - supplierProductId: 비활성화할 연결 기록 번호
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 연결 기록 존재 여부와 소유권을 확인한다.
     * 2. 활성 상태를 N으로 변경한다.
     * 3. 수정 시각을 기록한다.
     *
     * 반환:
     * - 비활성화된 공급업체별 상품 DTO
     *
     * 참고:
     * 현재 기능에는 별도의 실제 delete() 메서드가 없다.
     * 따라서 연결 기록은 삭제하지 않고 비활성화 방식으로 관리한다.
     */
    @Transactional
    public SupplierProductsDTO deactivate(
            Long supplierProductId,
            String loginId
    ) {
        SupplierProduct item = get(supplierProductId);

        checkOwnership(item, loginId);

        item.setIsActive("N");
        item.setUpdatedAt(LocalDateTime.now());

        return toDTO(item);
    }

    /*
     * 공급업체별 상품 연결 번호로 Entity를 조회한다.
     * 존재하지 않으면 예외를 발생시킨다.
     */
    private SupplierProduct get(Long supplierProductId) {
        return supplierProductRepository.findBySupplierProductId(supplierProductId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "공급업체 취급 상품을 찾을 수 없습니다."
                ));
    }

    /*
     * 공급업체를 조회하고, 현재 사업자 소속인지 확인한다.
     *
     * 다른 사업자의 공급업체에 상품을 연결하지 못하도록 검증한다.
     */
    private Supplier findSupplier(Long supplierId, Long businessId) {
        Supplier supplier = supplierRepository.findBySupplierId(supplierId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "공급업체를 찾을 수 없습니다."
                ));

        if (!supplier.getBusiness().getBusinessId().equals(businessId)) {
            throw new SecurityException("해당 공급업체에 접근할 권한이 없습니다.");
        }

        return supplier;
    }

    /*
     * 선택한 상품이 현재 사업자 소속의 활성 상품인지 확인한다.
     *
     * Repository의 existsActiveProductByBusinessId()는
     * 상품 번호와 사업자 번호를 기준으로 활성 상품 존재 여부를 확인한다.
     */
    private void validateProduct(Long productId, Long businessId) {
        if (!supplierProductRepository.existsActiveProductByBusinessId(
                productId,
                businessId
        )) {
            throw new IllegalArgumentException(
                    "사업자 소속 상품이 아니거나 상품이 비활성 상태입니다."
            );
        }
    }

    /*
     * 로그인 아이디를 기준으로 현재 계정이 소속된 사업자를 조회한다.
     */
    private Business currentBusiness(String loginId) {
        Account account = accountRepository.findByLoginId(loginId)
                .orElseThrow(() -> new IllegalStateException(
                        "계정을 찾을 수 없습니다."
                ));

        if (account.getBusiness() == null) {
            throw new IllegalStateException("사업자 소속 계정이 아닙니다.");
        }

        return account.getBusiness();
    }

    /*
     * 공급업체별 상품이 현재 로그인 사업자에 속하는지 확인한다.
     *
     * 공급업체 → 사업자 관계를 따라가서 로그인 사업자와 비교한다.
     */
    private void checkOwnership(SupplierProduct item, String loginId) {
        if (!item.getSupplier().getBusiness().getBusinessId()
                .equals(currentBusiness(loginId).getBusinessId())) {
            throw new SecurityException("해당 취급 상품에 접근할 권한이 없습니다.");
        }
    }

    /*
     * SupplierProduct Entity를 프론트엔드 응답용 DTO로 변환한다.
     */
    private SupplierProductsDTO toDTO(SupplierProduct item) {
        return new SupplierProductsDTO(
                item.getSupplierProductId(),
                item.getSupplier().getSupplierId(),
                item.getProductId(),
                item.getLeadTimeDays(),
                item.getIsActive(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
