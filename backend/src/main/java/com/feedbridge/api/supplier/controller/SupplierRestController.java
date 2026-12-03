package com.feedbridge.api.supplier.controller;
/*
 * 로그인 사업자의 공급업체 CRUD REST API를 제공하는 Controller이다.
 * Authentication의 로그인 아이디를 SupplierService에 전달해 소유권을 확인한다.
 */

import com.feedbridge.api.supplier.dto.SuppliersDTO;
import com.feedbridge.api.supplier.service.SupplierService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierRestController {

    private final SupplierService supplierService;

    public SupplierRestController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    public List<SuppliersDTO> findAll(
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) String contactNumber,
            @RequestParam(required = false) String isActive,
            Authentication auth
    ) {
        return supplierService.findAll(
                auth.getName(),
                supplierName,
                contactNumber,
                isActive
        );
    }

    @GetMapping("/{supplierId}")
    public SuppliersDTO findById(
            @PathVariable Long supplierId,
            Authentication auth
    ) {
        return supplierService.findById(
                supplierId,
                auth.getName()
        );
    }

    @PostMapping
    public SuppliersDTO create(
            @RequestBody SuppliersDTO request,
            Authentication auth
    ) {
        return supplierService.create(
                request,
                auth.getName()
        );
    }

    @PutMapping("/{supplierId}")
    public SuppliersDTO update(
            @PathVariable Long supplierId,
            @RequestBody SuppliersDTO request,
            Authentication auth
    ) {
        return supplierService.update(
                supplierId,
                request,
                auth.getName()
        );
    }

    @PatchMapping("/{supplierId}/deactivate")
    public SuppliersDTO deactivate(
            @PathVariable Long supplierId,
            Authentication auth
    ) {
        return supplierService.deactivate(
                supplierId,
                auth.getName()
        );
    }

    @DeleteMapping("/{supplierId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long supplierId,
            Authentication auth
    ) {
        supplierService.delete(
                supplierId,
                auth.getName()
        );
    }
}
