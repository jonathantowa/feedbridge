package com.feedbridge.api.farm.controller;
/*
 * /api/farms/{farmId}/consumptions 경로의 농가별 일일 소비량 CRUD API를 제공한다.
 * URL의 farmId와 로그인 계정을 Service에 전달해 소유권을 검증한다.
 */

import com.feedbridge.api.farm.dto.FarmDailyConsumptionsDTO;
import com.feedbridge.api.farm.service.FarmDailyConsumptionService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/farms/{farmId}/consumptions")
public class FarmDailyConsumptionRestController {

 private final FarmDailyConsumptionService service;

 public FarmDailyConsumptionRestController(
         FarmDailyConsumptionService service
 ) {
  this.service = service;
 }

 @GetMapping
 public List<FarmDailyConsumptionsDTO> findAll(
         @PathVariable Long farmId,
         Authentication auth
 ) {
  return service.findAll(
          farmId,
          auth.getName()
  );
 }

 @GetMapping("/{consumptionId}")
 public FarmDailyConsumptionsDTO findById(
         @PathVariable Long farmId,
         @PathVariable Long consumptionId,
         Authentication auth
 ) {
  return service.findById(
          farmId,
          consumptionId,
          auth.getName()
  );
 }

 @PostMapping
 @ResponseStatus(HttpStatus.CREATED)
 public FarmDailyConsumptionsDTO create(
         @PathVariable Long farmId,
         @RequestBody FarmDailyConsumptionsDTO request,
         Authentication auth
 ) {
  return service.create(
          farmId,
          request,
          auth.getName()
  );
 }

 @PutMapping("/{consumptionId}")
 public FarmDailyConsumptionsDTO update(
         @PathVariable Long farmId,
         @PathVariable Long consumptionId,
         @RequestBody FarmDailyConsumptionsDTO request,
         Authentication auth
 ) {
  return service.update(
          farmId,
          consumptionId,
          request,
          auth.getName()
  );
 }

 @DeleteMapping("/{consumptionId}")
 @ResponseStatus(HttpStatus.NO_CONTENT)
 public void delete(
         @PathVariable Long farmId,
         @PathVariable Long consumptionId,
         Authentication auth
 ) {
  service.delete(
          farmId,
          consumptionId,
          auth.getName()
  );
 }
}
