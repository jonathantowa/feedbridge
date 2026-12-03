package com.feedbridge.api.supplier.controller;
/*
 * 공급업체별 상품의 조회·등록·수정·비활성화 REST API를 제공하는 Controller이다.
 */

import com.feedbridge.api.supplier.dto.SupplierProductsDTO;
import com.feedbridge.api.supplier.service.SupplierProductService;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/supplier-products")
public class SupplierProductRestController {

    private final SupplierProductService supplierProductService;

    public SupplierProductRestController(
            SupplierProductService supplierProductService
    ) {
        this.supplierProductService = supplierProductService;
    }

    @GetMapping
    public List<SupplierProductsDTO> findAll(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String isActive,
            Authentication auth
    ) {
        return supplierProductService.findAll(
                auth.getName(),
                supplierId,
                productId,
                isActive
        );
    }

    @GetMapping("/{supplierProductId}")
    public SupplierProductsDTO findById(
            @PathVariable Long supplierProductId,
            Authentication auth
    ) {
        return supplierProductService.findById(
                supplierProductId,
                auth.getName()
        );
    }

    @PostMapping
    public SupplierProductsDTO create(
            @RequestBody SupplierProductsDTO request,
            Authentication auth
    ) {
        return supplierProductService.create(
                request,
                auth.getName()
        );
    }

    @PutMapping("/{supplierProductId}")
    public SupplierProductsDTO update(
            @PathVariable Long supplierProductId,
            @RequestBody SupplierProductsDTO request,
            Authentication auth
    ) {
        return supplierProductService.update(
                supplierProductId,
                request,
                auth.getName()
        );
    }

    @PatchMapping("/{supplierProductId}/deactivate")
    public SupplierProductsDTO deactivate(
            @PathVariable Long supplierProductId,
            Authentication auth
    ) {
        return supplierProductService.deactivate(
                supplierProductId,
                auth.getName()
        );
    }
}
