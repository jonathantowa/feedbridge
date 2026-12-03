package com.feedbridge.api.farm.controller;
/*
 * React 농가 화면 경로를 Thymeleaf 템플릿으로 연결하는 Controller이다.
 * 데이터 CRUD 요청은 이 Controller가 아니라 FarmRestController가 처리한다.
 */

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FarmReactController {
    @GetMapping({"/farm", "/farm/"})
    public String farmPage() {
        return "farm/farm_axiosreact";
    }
}
