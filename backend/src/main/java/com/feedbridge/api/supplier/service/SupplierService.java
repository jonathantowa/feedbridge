package com.feedbridge.api.supplier.service;
/*
 * 공급업체 CRUD와 로그인 사업자의 소유권 검증을 처리하는 Service이다.
 * 실제 삭제 시에는 연결된 공급업체별 상품을 먼저 삭제하고 외래키 오류를 확인한다.
 */

import com.feedbridge.api.auth.entity.Account;
import com.feedbridge.api.auth.entity.Business;
import com.feedbridge.api.auth.repository.AccountRepository;
import com.feedbridge.api.supplier.dto.SuppliersDTO;
import com.feedbridge.api.supplier.entity.Supplier;
import com.feedbridge.api.supplier.repository.SupplierProductRepository;
import com.feedbridge.api.supplier.repository.SupplierRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/*
 * 공급업체의 조회·등록·수정·비활성화·삭제를 처리하는 Service 계층이다.
 *
 * 핵심 역할:
 * - 로그인 계정이 소속된 사업자 확인
 * - 해당 사업자 소속 공급업체인지 확인
 * - 공급업체별 상품 연결 관계 처리
 * - Supplier Entity와 SuppliersDTO 변환
 */
@Service
@Transactional(readOnly = true)
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final AccountRepository accountRepository;
    private final SupplierProductRepository supplierProductRepository;

    public SupplierService(
            SupplierRepository supplierRepository,
            AccountRepository accountRepository,
            SupplierProductRepository supplierProductRepository
    ) {
        this.supplierRepository = supplierRepository;
        this.accountRepository = accountRepository;
        this.supplierProductRepository = supplierProductRepository;
    }

    /*
     * 현재 로그인 사업자에 등록된 공급업체를 전체 조회한다.
     *
     * 입력:
     * - loginId: 현재 로그인한 사용자 아이디
     * - supplierName: 공급업체명 검색 조건
     * - contactNumber: 연락처 검색 조건
     * - isActive: 활성 상태 검색 조건
     *
     * 처리:
     * 1. 로그인 계정의 사업자를 조회한다.
     * 2. 해당 사업자에 속한 공급업체만 조회한다.
     * 3. 전달된 검색 조건이 있을 때만 Stream filter로 결과를 제한한다.
     * 4. Entity 목록을 DTO 목록으로 변환한다.
     *
     * 반환:
     * - 검색 조건에 맞는 공급업체 DTO 목록
     */
    public List<SuppliersDTO> findAll(
            String loginId,
            String supplierName,
            String contactNumber,
            String isActive
    ) {
        Long businessId = currentBusiness(loginId).getBusinessId();

        return supplierRepository.findAllByBusinessBusinessId(businessId)
                .stream()
                .filter(supplier ->
                        supplierName == null
                                || supplier.getSupplierName().contains(supplierName)
                )
                .filter(supplier ->
                        contactNumber == null
                                || (supplier.getContactNumber() != null
                                && supplier.getContactNumber().contains(contactNumber))
                )
                .filter(supplier ->
                        isActive == null
                                || supplier.getIsActive().equals(isActive)
                )
                .map(this::toDTO)
                .toList();
    }

    /*
     * 공급업체 한 건을 조회한다.
     *
     * 입력:
     * - supplierId: 조회할 공급업체 번호
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 공급업체 존재 여부를 확인한다.
     * 2. 로그인 사업자가 해당 공급업체의 소유자인지 확인한다.
     * 3. Entity를 DTO로 변환한다.
     *
     * 반환:
     * - 공급업체 DTO
     */
    public SuppliersDTO findById(Long supplierId, String loginId) {
        Supplier supplier = get(supplierId);

        checkOwnership(supplier, loginId);

        return toDTO(supplier);
    }

    /*
     * 현재 로그인 사업자에 새 공급업체를 등록한다.
     *
     * 입력:
     * - request: 공급업체명, 연락처, 주소
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 로그인 계정에 연결된 사업자를 조회한다.
     * 2. Supplier Entity를 생성한다.
     * 3. 요청값과 기본 활성 상태(Y), 생성 시각을 Setter로 설정한다.
     * 4. 공급업체를 저장하고 DTO로 변환한다.
     *
     * 반환:
     * - 저장된 공급업체 DTO
     */
    @Transactional
    public SuppliersDTO create(SuppliersDTO request, String loginId) {
        Supplier supplier = new Supplier();

        supplier.setBusiness(currentBusiness(loginId));
        supplier.setSupplierName(request.getSupplierName());
        supplier.setContactNumber(request.getContactNumber());
        supplier.setAddress(request.getAddress());
        supplier.setIsActive("Y");
        supplier.setCreatedAt(LocalDateTime.now());

        return toDTO(supplierRepository.save(supplier));
    }

    /*
     * 공급업체 정보를 수정한다.
     *
     * 입력:
     * - supplierId: 수정할 공급업체 번호
     * - request: 수정할 공급업체 정보
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 공급업체 존재 여부를 확인한다.
     * 2. 현재 로그인 사업자의 공급업체인지 확인한다.
     * 3. 수정 가능한 필드를 Setter로 변경한다.
     * 4. 수정 시각을 저장한다.
     *
     * 반환:
     * - 수정된 공급업체 DTO
     *
     * 참고:
     * @Transactional 안에서 관리 중인 Entity를 수정하므로
     * JPA의 변경 감지 기능으로 UPDATE가 반영된다.
     */
    @Transactional
    public SuppliersDTO update(
            Long supplierId,
            SuppliersDTO request,
            String loginId
    ) {
        Supplier supplier = get(supplierId);

        checkOwnership(supplier, loginId);

        supplier.setSupplierName(request.getSupplierName());
        supplier.setContactNumber(request.getContactNumber());
        supplier.setAddress(request.getAddress());
        supplier.setIsActive(request.getIsActive());
        supplier.setUpdatedAt(LocalDateTime.now());

        return toDTO(supplier);
    }

    /*
     * 공급업체를 비활성 상태로 변경한다.
     *
     * 입력:
     * - supplierId: 비활성화할 공급업체 번호
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 공급업체 존재 여부와 소유권을 확인한다.
     * 2. isActive 값을 N으로 변경한다.
     * 3. 수정 시각을 기록한다.
     *
     * 반환:
     * - 비활성화된 공급업체 DTO
     *
     * 참고:
     * 비활성화는 DB 행을 삭제하지 않는다.
     * 기존 공급업체별 상품과 업무 기록을 유지하면서 화면상 사용만 중단할 수 있다.
     */
    @Transactional
    public SuppliersDTO deactivate(Long supplierId, String loginId) {
        Supplier supplier = get(supplierId);

        checkOwnership(supplier, loginId);

        supplier.setIsActive("N");
        supplier.setUpdatedAt(LocalDateTime.now());

        return toDTO(supplier);
    }

    /*
     * 공급업체를 실제 삭제한다.
     *
     * 입력:
     * - supplierId: 삭제할 공급업체 번호
     * - loginId: 현재 로그인한 사용자 아이디
     *
     * 처리:
     * 1. 공급업체 존재 여부와 소유권을 확인한다.
     * 2. 해당 공급업체에 연결된 공급업체별 상품을 먼저 삭제한다.
     * 3. flush()로 연결 상품 삭제 SQL을 먼저 DB에 반영한다.
     * 4. 공급업체를 삭제하고 다시 flush()한다.
     * 5. 다른 업무 데이터가 연결되어 삭제할 수 없으면 409 CONFLICT를 반환한다.
     *
     * 반환:
     * - 없음
     *
     * 참고:
     * 이 메서드는 deactivate()와 달리 실제 DELETE 방식이다.
     */
    @Transactional
    public void delete(Long supplierId, String loginId) {
        Supplier supplier = supplierRepository.findBySupplierId(supplierId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "공급업체를 찾을 수 없습니다."
                ));

        checkOwnership(supplier, loginId);

        // 비활성 연결도 업무 기록이므로 함께 삭제하지 않고 공급업체 삭제를 차단한다.
        if (supplierProductRepository.existsBySupplierSupplierId(supplierId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "연결된 공급상품이 있어 공급업체를 삭제할 수 없습니다. 공급 중단 또는 비활성화를 이용해 주세요.");
        }
        try {
            supplierRepository.delete(supplier);

            // 공급업체 삭제 시 FK 오류가 있는지 즉시 확인한다.
            supplierRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "발주 등 연결된 기록이 있어 공급업체를 삭제할 수 없습니다.",
                    exception
            );
        }
    }

    /*
     * 공급업체 번호로 Entity를 조회한다.
     * 존재하지 않으면 현재 구현처럼 IllegalArgumentException을 발생시킨다.
     */
    private Supplier get(Long supplierId) {
        return supplierRepository.findBySupplierId(supplierId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "공급업체를 찾을 수 없습니다."
                ));
    }

    /*
     * 로그인 아이디를 기준으로 계정과 연결된 사업자를 조회한다.
     *
     * 사업자에 소속되지 않은 계정은 공급업체 관리 기능을 사용할 수 없다.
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
     * 공급업체가 현재 로그인 사업자에 속하는지 확인한다.
     *
     * 이유:
     * 다른 사업자의 공급업체를 조회·수정·비활성화·삭제하지 못하도록 보호한다.
     */
    private void checkOwnership(Supplier supplier, String loginId) {
        if (!supplier.getBusiness().getBusinessId()
                .equals(currentBusiness(loginId).getBusinessId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "해당 공급업체에 접근할 권한이 없습니다."
            );
        }
    }

    /*
     * Supplier Entity를 프론트엔드 응답용 DTO로 변환한다.
     */
    private SuppliersDTO toDTO(Supplier supplier) {
        return new SuppliersDTO(
                supplier.getSupplierId(),
                supplier.getBusiness().getBusinessId(),
                supplier.getSupplierName(),
                supplier.getContactNumber(),
                supplier.getAddress(),
                supplier.getIsActive(),
                supplier.getCreatedAt(),
                supplier.getUpdatedAt()
        );
    }
}
