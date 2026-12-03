package com.feedbridge.api.auth.controller;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
/*
 * React 프론트엔드에 CSRF 토큰을 전달하는 REST Controller이다.
 * CSRF 토큰은 외부 사이트가 로그인 사용자의 세션을 악용해 요청하는 공격을 막는다.
 * 주석 적용 위치(이 코드 블록의 주석 포함 기준):
 * - csrf(): 28행부터
 */
@RestController
public class CsrfRestController {
    /*
     * 현재 세션의 CSRF 토큰과 요청 헤더 이름을 반환한다.
     * 입력:
     * - token: Spring Security가 현재 요청에 맞춰 제공하는 CSRF 토큰
     * 처리:
     * 1. 현재 세션의 토큰값과 헤더 이름을 가져온다.
     * 2. 프론트엔드가 Axios 요청 헤더에 넣을 수 있도록 TokenResponse로 구성한다.
     * 3. noStore 설정으로 브라우저가 토큰 응답을 캐시하지 못하게 한다.
     * 반환:
     * - headerName과 token 값을 가진 CSRF 토큰 응답
     */
    @GetMapping("/api/csrf")
    public ResponseEntity<TokenResponse> csrf(CsrfToken token) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new TokenResponse(token.getHeaderName(), token.getToken()));
    }
    // CSRF 토큰 응답 전용 DTO이며 record는 변경 불가능한 데이터 객체이다.
    public record TokenResponse(String headerName, String token) {
    }
}
