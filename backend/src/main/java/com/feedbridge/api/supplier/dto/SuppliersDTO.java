package com.feedbridge.api.supplier.dto;
/*
 * 공급업체 CRUD 요청·응답 데이터를 전달하는 DTO이다.
 * 공급업체명·연락처·주소·활성 상태를 프론트와 주고받는다.
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SuppliersDTO {
    private Long supplierId;
    private Long businessId;
    private String supplierName;
    private String contactNumber;
    private String address;
    private String isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
