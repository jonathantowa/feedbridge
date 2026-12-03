package com.feedbridge.api.auth.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
/*
 * React 로그인 화면으로 연결되는 Thymeleaf 화면 경로 Controller이다.
 * 이 Controller는 로그인 인증을 직접 처리하지 않는다.
 * 실제 아이디·비밀번호 인증은 Spring Security 필터가 처리한다.
 * 주석 적용 위치(이 코드 블록의 주석 포함 기준):
 * - root(): 22행부터
 * - loginPage(): 37행부터
 */
@Controller
public class LoginReactController {
    /*
     * 웹사이트 최상위 주소 접근 시 로그인 화면으로 이동시킨다.
     * 요청:
     * - GET /
     * 반환:
     * - /login 경로로 리다이렉트
     */
    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }
    /*
     * 로그인 화면의 Thymeleaf 템플릿을 반환한다.
     * 요청:
     * - GET /login
     * - GET /login/
     * 반환:
     * - templates/login/login_axiosreact.html
     * 참고:
     * - 반환 문자열은 파일 경로가 아니라 Thymeleaf 템플릿 이름이다.
     * - templates 폴더 아래의 .html 확장자는 생략한다.
     */
    @GetMapping({"/login", "/login/"})
    public String loginPage() {
        return "login/login_axiosreact";
    }
}
