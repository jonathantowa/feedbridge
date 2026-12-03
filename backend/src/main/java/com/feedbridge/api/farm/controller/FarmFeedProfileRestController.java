package com.feedbridge.api.farm.controller;
/*
 * /api/farms/{farmId}/feed-profiles 경로의 농가별 사료 보유량 CRUD API를 제공한다.
 * URL의 farmId와 로그인 계정은 Service에서 해당 농가 접근 권한을 확인하는 데 사용한다.
 */

import com.feedbridge.api.farm.dto.FarmFeedProfilesDTO;
import com.feedbridge.api.farm.service.FarmFeedProfileService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/farms/{farmId}/feed-profiles")
public class FarmFeedProfileRestController {

 private final FarmFeedProfileService service;

 public FarmFeedProfileRestController(
         FarmFeedProfileService service
 ) {
  this.service = service;
 }

 @GetMapping
 public List<FarmFeedProfilesDTO> findAll(
         @PathVariable Long farmId,
         Authentication auth
 ) {
  return service.findAll(
          farmId,
          auth.getName()
  );
 }

 @GetMapping("/{profileId}")
 public FarmFeedProfilesDTO findById(
         @PathVariable Long farmId,
         @PathVariable Long profileId,
         Authentication auth
 ) {
  return service.findById(
          farmId,
          profileId,
          auth.getName()
  );
 }

 @PostMapping
 @ResponseStatus(HttpStatus.CREATED)
 public FarmFeedProfilesDTO create(
         @PathVariable Long farmId,
         @RequestBody FarmFeedProfilesDTO request,
         Authentication auth
 ) {
  return service.create(
          farmId,
          request,
          auth.getName()
  );
 }

 @PutMapping("/{profileId}")
 public FarmFeedProfilesDTO update(
         @PathVariable Long farmId,
         @PathVariable Long profileId,
         @RequestBody FarmFeedProfilesDTO request,
         Authentication auth
 ) {
  return service.update(
          farmId,
          profileId,
          request,
          auth.getName()
  );
 }

 @DeleteMapping("/{profileId}")
 @ResponseStatus(HttpStatus.NO_CONTENT)
 public void delete(
         @PathVariable Long farmId,
         @PathVariable Long profileId,
         Authentication auth
 ) {
  service.delete(
          farmId,
          profileId,
          auth.getName()
  );
 }
}
