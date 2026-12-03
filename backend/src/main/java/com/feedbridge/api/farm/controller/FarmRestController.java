package com.feedbridge.api.farm.controller;
/*
 * 로그인 사업자의 농가 CRUD REST API를 제공하는 Controller이다.
 * 요청의 Authentication에서 로그인 아이디를 받아 FarmService의 소유권 검증에 전달한다.
 */

import com.feedbridge.api.farm.dto.FarmsDTO;
import com.feedbridge.api.farm.service.FarmService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/farms")
public class FarmRestController {

    private final FarmService farmService;

    public FarmRestController(FarmService farmService) {
        this.farmService = farmService;
    }

    @GetMapping
    public List<FarmsDTO> findAll(
            @RequestParam(required = false) String farmName,
            @RequestParam(required = false) String contactNumber,
            @RequestParam(required = false) String isActive,
            Authentication auth
    ) {
        return farmService.findAll(
                auth.getName(),
                role(auth),
                farmName,
                contactNumber,
                isActive
        );
    }

    @GetMapping("/{farmId}")
    public FarmsDTO findById(
            @PathVariable Long farmId,
            Authentication auth
    ) {
        return farmService.findById(
                farmId,
                auth.getName(),
                role(auth)
        );
    }

    @PostMapping
    public FarmsDTO create(
            @RequestBody FarmsDTO request,
            Authentication auth
    ) {
        return farmService.create(
                request,
                auth.getName(),
                role(auth)
        );
    }

    @PutMapping("/{farmId}")
    public FarmsDTO update(
            @PathVariable Long farmId,
            @RequestBody FarmsDTO request,
            Authentication auth
    ) {
        return farmService.update(
                farmId,
                request,
                auth.getName(),
                role(auth)
        );
    }

    @PatchMapping("/{farmId}/deactivate")
    public FarmsDTO deactivate(
            @PathVariable Long farmId,
            Authentication auth
    ) {
        return farmService.deactivate(
                farmId,
                auth.getName(),
                role(auth)
        );
    }

    @DeleteMapping("/{farmId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long farmId,
            Authentication auth
    ) {
        farmService.delete(
                farmId,
                auth.getName(),
                role(auth)
        );
    }

    private String role(Authentication auth) {
        return auth.getAuthorities()
                .stream()
                .findFirst()
                .map(authority ->
                        authority.getAuthority().replace("ROLE_", ""))
                .orElseThrow(() ->
                        new IllegalStateException("사용자 권한이 없습니다."));
    }
}
