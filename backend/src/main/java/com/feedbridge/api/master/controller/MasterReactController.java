package com.feedbridge.api.master.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/*
 * 마스터 React 화면 템플릿을 반환하는 경로 Controller이다.
 * 실제 계정·사업자 API 요청은 React 화면이 별도 REST API로 전송한다.
 */
@Controller
public class MasterReactController {
    /* 요청: GET /master 또는 /master/ | 반환: templates/master/master_axiosreact.html */
    @GetMapping({"/master", "/master/"})
    public String masterPage() {
        return "master/master_axiosreact";
    }
}
