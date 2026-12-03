package com.feedbridge.api.supplier.controller;
/*
 * React 공급업체별 상품 화면 경로를 Thymeleaf 템플릿으로 연결하는 Controller이다.
 */

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SupplierProductReactController {
    @GetMapping({"/supplier-products", "/supplier-products/", "/supplier-products/**"})
    public String supplierProductPage() {
        return "supplierproduct/supplierproduct_axiosreact";
    }
}
