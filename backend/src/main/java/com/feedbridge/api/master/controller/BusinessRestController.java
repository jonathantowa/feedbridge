package com.feedbridge.api.master.controller;

import com.feedbridge.api.auth.dto.BusinessesDTO;
import com.feedbridge.api.master.service.BusinessService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
/*
 * 마스터 권한의 사업자 CRUD REST API를 제공하는 Controller이다.
 * @RequestParam은 전체조회 검색 조건을 선택적으로 받고, @PathVariable은 대상 사업자를 식별한다.
 */
@RestController
@RequestMapping("/api/businesses")
public class BusinessRestController {
    private final BusinessService businessService;

    public BusinessRestController(BusinessService businessService) {
        this.businessService = businessService;
    }

    @GetMapping
    public List<BusinessesDTO> findAll(@RequestParam(required = false) String businessNumber,
                                       @RequestParam(required = false) String businessName,
                                       @RequestParam(required = false) String contactNumber) {
        return businessService.findAll(businessNumber, businessName, contactNumber);
    }

    @GetMapping("/{businessId}")
    public BusinessesDTO findById(@PathVariable Long businessId) {
        return businessService.findById(businessId);
    }

    @PostMapping
    public ResponseEntity<BusinessesDTO> create(@RequestBody BusinessesDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(businessService.create(request));
    }

    @PutMapping("/{businessId}")
    public BusinessesDTO update(@PathVariable Long businessId, @RequestBody BusinessesDTO request) {
        return businessService.update(businessId, request);
    }

    @PatchMapping("/{businessId}/deactivate")
    public BusinessesDTO deactivate(@PathVariable Long businessId) {
        return businessService.deactivate(businessId);
    }

    @DeleteMapping("/{businessId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long businessId) {
        businessService.delete(businessId);
    }
}
