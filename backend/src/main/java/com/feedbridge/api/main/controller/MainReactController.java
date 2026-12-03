package com.feedbridge.api.main.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/*
 * React 메인 화면 템플릿을 반환하는 경로 Controller이다.
 * 인증·업무 데이터 처리는 하지 않으며, React 진입 HTML만 반환한다.
 */
@Controller
public class MainReactController {
    /* 요청: GET /main 또는 /main/ | 반환: templates/main/main_axiosreact.html */
    @GetMapping({"/main", "/main/"})
    public String mainPage() {
        return "main/main_axiosreact";
    }
}
