package com.feedbridge.api.supplier.controller;
/*
 * React 공급업체 화면 경로를 Thymeleaf 템플릿으로 연결하는 Controller이다.
 * 데이터 CRUD 요청은 SupplierRestController가 처리한다.
 */

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SupplierReactController {
    @GetMapping({"/supplier", "/supplier/", "/supplier/**"})
    public String supplierPage() { return "supplier/supplier_axiosreact"; }
}
