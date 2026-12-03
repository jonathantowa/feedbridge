package com.feedbridge.api.master.controller;

import com.feedbridge.api.auth.dto.AccountsDTO;
import com.feedbridge.api.master.service.AccountService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
/*
 * 마스터 권한의 계정 CRUD API를 제공하는 REST Controller이다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - findAll(): 검색 조건을 받는 계정 전체조회
 * - create()·update(): 요청 DTO를 AccountService에 전달
 * - deactivate()·delete(): 비활성화와 실제 삭제 처리
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountRestController {
    private final AccountService accountService;

    public AccountRestController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    // @RequestParam은 URL 검색 조건을 선택적으로 받는다.
    public List<AccountsDTO> findAll(@RequestParam(required = false) String loginId,
                                     @RequestParam(required = false) String role,
                                     @RequestParam(required = false) Long businessId,
                                     @RequestParam(required = false) String isActive) {
        return accountService.findAll(loginId, role, businessId, isActive);
    }

    @GetMapping("/{accountId}")
    public AccountsDTO findById(@PathVariable Long accountId) {
        return accountService.findById(accountId);
    }

    @PostMapping
    public ResponseEntity<AccountsDTO> create(@RequestBody AccountsDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(request));
    }

    @PutMapping("/{accountId}")
    public AccountsDTO update(@PathVariable Long accountId, @RequestBody AccountsDTO request) {
        return accountService.update(accountId, request);
    }

    @PatchMapping("/{accountId}/deactivate")
    public AccountsDTO deactivate(@PathVariable Long accountId) {
        return accountService.deactivate(accountId);
    }

    @DeleteMapping("/{accountId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long accountId, java.security.Principal principal) {
        // Principal에서 요청자 로그인 ID를 꺼내 자기 자신 삭제를 Service에서 막는다.
        accountService.delete(accountId, principal.getName());
    }
}
