package com.feedbridge.security.config;

import com.feedbridge.api.auth.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.List;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;

/*
 * Spring Security의 인증·인가 규칙을 설정하는 클래스이다.
 *
 * URL별 접근 권한, 로그인·로그아웃 처리, CORS·CSRF,
 * 비밀번호 해시, 비활성 계정의 세션 차단을 담당한다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - passwordEncoder(): 61행부터, 내부 encode()·matches()·derive() 포함
 * - corsConfigurationSource(): 194행부터
 * - securityFilterChain(): 237행부터
 * - 내부 doFilterInternal(): 336행부터
 * 분석 흐름: React 로그인 요청 → Spring Security 필터 → CustomUserDetailsService → AccountRepository → PasswordEncoder.matches()
 */
@Configuration
public class SecurityConfig {

    // 로그인 아이디로 계정을 조회하고 UserDetails를 구성하는 서비스
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    /*
     * 비밀번호를 해시로 저장하고 로그인 시 비밀번호를 비교하는 객체를 등록한다.
     *
     * 입력:
     * - 계정 생성·수정 시 사용자가 입력한 평문 비밀번호
     * - 로그인 시 입력 비밀번호와 DB에 저장된 해시 문자열
     *
     * 처리:
     * - PBKDF2WithHmacSHA256 방식으로 비밀번호 해시를 생성한다.
     * - 비밀번호마다 다른 Salt를 사용한다.
     *
     * 반환:
     * - Spring Security와 AccountService에서 사용할 PasswordEncoder 객체
     *
     * 검증 이유:
     * - DB에 평문 비밀번호를 저장하지 않기 위함이다.
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new PasswordEncoder() {

            // 비밀번호마다 다른 Salt를 만들기 위한 안전한 난수 생성기
            private final SecureRandom secureRandom = new SecureRandom();

            // Salt 길이: 16바이트 = 16진수 문자열 32자리
            private static final int SALT_BYTES = 16;

            // PBKDF2 반복 횟수
            private static final int ITERATIONS = 310_000;

            // 해시 길이: 256비트 = 32바이트 = 16진수 문자열 64자리
            private static final int HASH_BITS = 256;

            /*
             * 평문 비밀번호를 DB 저장용 Salt 포함 해시 문자열로 변환한다.
             *
             * 입력:
             * - rawPassword: 계정 생성·수정 시 입력된 평문 비밀번호
             *
             * 처리:
             * 1. 16바이트 Salt를 새로 생성한다.
             * 2. 평문 비밀번호와 Salt로 PBKDF2 해시를 생성한다.
             * 3. Salt와 해시를 16진수 문자열로 변환해 이어 붙인다.
             *
             * 반환:
             * - Salt 32자리와 해시 64자리를 합친 96자리 문자열
             *
             * 검증 이유:
             * - 같은 비밀번호라도 Salt가 다르면 저장 해시가 달라진다.
             */
            @Override
            public String encode(CharSequence rawPassword) {
                byte[] salt = new byte[SALT_BYTES];
                secureRandom.nextBytes(salt);

                return toHex(salt) + toHex(derive(rawPassword, salt));
            }

            /*
             * 로그인 인증 과정에서 입력 비밀번호와 DB의 저장 해시를 비교한다.
             *
             * 입력:
             * - rawPassword: 로그인 화면에서 전달된 평문 비밀번호
             * - encodedPassword: Account 엔티티에 저장된 Salt 포함 해시 문자열
             *
             * 처리:
             * 1. 저장 문자열 길이가 96자리인지 확인한다.
             * 2. 앞 32자리에서 Salt를 복원한다.
             * 3. 뒤 64자리에서 기존 해시값을 복원한다.
             * 4. 같은 Salt와 입력 비밀번호로 새 해시를 생성한다.
             * 5. 기존 해시와 새 해시를 비교한다.
             *
             * 반환:
             * - 비밀번호가 일치하면 true
             * - 비밀번호가 다르거나 해시 형식이 잘못되면 false
             *
             * 검증 이유:
             * - DB에는 평문 비밀번호가 아닌 Salt 포함 해시만 저장한다.
             * - 로그인 시에도 저장된 Salt를 사용해야 같은 결과를 비교할 수 있다.
             */
            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                if (encodedPassword == null || encodedPassword.length() != 96) {
                    return false;
                }

                try {
                    byte[] salt = fromHex(encodedPassword.substring(0, 32));
                    byte[] expected = fromHex(encodedPassword.substring(32));
                    byte[] actual = derive(rawPassword, salt);

                    // 일반 문자열 비교보다 안전하게 해시 바이트 배열을 비교
                    return MessageDigest.isEqual(expected, actual);

                } catch (IllegalArgumentException exception) {
                    // 저장된 해시 형식이 올바르지 않으면 로그인 실패로 처리
                    return false;
                }
            }

            /*
             * PBKDF2WithHmacSHA256 방식으로 해시 바이트 배열을 생성한다.
             *
             * 입력:
             * - rawPassword: 사용자가 입력한 평문 비밀번호
             * - salt: encode()에서 생성하거나 matches()에서 복원한 Salt
             *
             * 처리:
             * - 비밀번호, Salt, 반복 횟수, 해시 길이를 사용해 해시를 생성한다.
             *
             * 반환:
             * - 256비트 길이의 해시 바이트 배열
             *
             * 검증 이유:
             * - 반복 해시를 사용해 비밀번호 추측 공격에 필요한 시간을 늘린다.
             */
            private byte[] derive(CharSequence rawPassword, byte[] salt) {
                try {
                    KeySpec spec = new PBEKeySpec(
                            rawPassword.toString().toCharArray(),
                            salt,
                            ITERATIONS,
                            HASH_BITS
                    );

                    return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                            .generateSecret(spec)
                            .getEncoded();

                } catch (Exception exception) {
                    throw new IllegalStateException(
                            "비밀번호 해시 처리에 실패했습니다.",
                            exception
                    );
                }
            }

            // 바이트 배열을 DB 저장용 16진수 문자열로 변환
            private String toHex(byte[] value) {
                StringBuilder result = new StringBuilder(value.length * 2);

                for (byte item : value) {
                    result.append(String.format("%02x", item));
                }

                return result.toString();
            }

            // DB에서 읽은 16진수 문자열을 바이트 배열로 복원
            private byte[] fromHex(String value) {
                if ((value.length() & 1) != 0) {
                    throw new IllegalArgumentException("잘못된 해시 형식입니다.");
                }

                byte[] result = new byte[value.length() / 2];

                for (int index = 0; index < value.length(); index += 2) {
                    int high = Character.digit(value.charAt(index), 16);
                    int low = Character.digit(value.charAt(index + 1), 16);

                    if (high < 0 || low < 0) {
                        throw new IllegalArgumentException("잘못된 해시 형식입니다.");
                    }

                    result[index / 2] = (byte) ((high << 4) + low);
                }

                return result;
            }
        };
    }

    /*
     * React 개발 서버와 백엔드 API 사이의 교차 출처 요청 규칙을 설정한다.
     *
     * 입력:
     * - React 개발 서버의 주소, HTTP 메서드, 요청 헤더
     *
     * 처리:
     * - 허용할 출처·메서드·헤더를 등록한다.
     * - 세션 쿠키를 포함한 요청을 허용한다.
     *
     * 반환:
     * - 모든 URL에 적용할 CorsConfigurationSource 객체
     *
     * 검증 이유:
     * - localhost와 127.0.0.1은 브라우저에서 서로 다른 출처로 취급된다.
     * - 세션 쿠키를 보내야 로그인 상태를 유지할 수 있다.
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // React 개발 서버 주소 허용
        configuration.setAllowedOrigins(List.of(
                "http://127.0.0.1:5173",
                "http://localhost:5173"
        ));

        // 프론트엔드에서 사용할 HTTP 메서드 허용
        configuration.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));

        // JSON 요청과 CSRF 토큰 요청에 필요한 헤더 허용
        configuration.setAllowedHeaders(List.of(
                "Content-Type",
                "X-CSRF-TOKEN",
                "X-XSRF-TOKEN"
        ));

        // 로그인 세션 쿠키를 포함한 요청 허용
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        // 모든 URL에 위 CORS 규칙 적용
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    /*
     * Spring Security의 보안 필터 체인을 구성한다.
     *
     * 입력:
     * - HttpSecurity: Spring Security 보안 규칙을 설정하는 객체
     *
     * 처리:
     * 1. CORS와 CSRF 규칙을 적용한다.
     * 2. URL별 접근 권한을 설정한다.
     * 3. /api/login 로그인 처리 경로를 등록한다.
     * 4. /api/logout 로그아웃 처리 경로를 등록한다.
     * 5. API 인증 실패 시 401 응답을 반환하도록 설정한다.
     * 6. 비활성 계정의 기존 세션을 차단하는 필터를 추가한다.
     *
     * 반환:
     * - Spring Security가 요청마다 실행할 SecurityFilterChain 객체
     *
     * 검증 이유:
     * - 로그인 요청은 일반 Controller가 아니라 Spring Security 인증 필터가 처리한다.
     * - URL과 역할에 따라 허용된 사용자만 API에 접근해야 한다.
     */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 위에서 등록한 CORS 설정 사용
                .cors(cors -> {})

                // CSRF 토큰을 발급하는 API만 토큰 검사 예외 처리
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/csrf"))

                // URL별 접근 권한 설정
                .authorizeHttpRequests(auth -> auth

                        // 브라우저의 CORS 사전 요청은 로그인 없이 허용
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // 로그인 전에도 필요한 화면·정적 파일·인증 경로 허용
                        .requestMatchers(
                                "/",
                                "/login",
                                "/login/**",
                                "/api/csrf",
                                "/api/login",
                                "/css/**",
                                "/js/**",
                                "/assets/**"
                        ).permitAll()

                        // 마스터 전용 화면과 계정·사업자 관리 API
                        .requestMatchers("/master", "/master/**").hasRole("MASTER")
                        .requestMatchers("/api/businesses/**", "/api/accounts/**")
                        .hasRole("MASTER")

                        // 사업자 전용 농가·공급업체·공급상품 API
                        .requestMatchers("/api/farms/**").hasRole("BUSINESS")
                        .requestMatchers("/api/suppliers/**", "/api/supplier-products/**")
                        .hasRole("BUSINESS")
                        .requestMatchers("/api/ai/**").hasRole("BUSINESS")

                        // 위 규칙에 없는 모든 요청은 로그인 필요
                        .anyRequest().authenticated()
                )

                /*
                 * /api/login 요청을 Spring Security 로그인 필터가 처리하도록 설정한다.
                 *
                 * React 로그인 화면은 login_id와 password를 전송한다.
                 * Spring Security는 CustomUserDetailsService로 계정을 조회하고,
                 * PasswordEncoder.matches()로 비밀번호를 비교한다.
                 */
                .formLogin(form -> form
                        .loginProcessingUrl("/api/login")
                        .usernameParameter("login_id")
                        .passwordParameter("password")

                        // 인증 성공 시 세션을 생성하고 204 응답 반환
                        .successHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_NO_CONTENT)
                        )

                        // 아이디 또는 비밀번호가 다르면 401 응답 반환
                        .failureHandler((request, response, exception) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED)
                        )
                )

                /*
                 * /api/logout 요청을 Spring Security 로그아웃 필터가 처리하도록 설정한다.
                 *
                 * 로그아웃 처리 후 세션과 인증 정보가 정리되며 204 응답을 반환한다.
                 */
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_NO_CONTENT)
                        )
                )

                /*
                 * 로그인하지 않은 사용자가 /api/** 경로를 요청하면 401 응답을 반환한다.
                 *
                 * React는 401 응답을 받으면 로그인 상태를 다시 확인하거나
                 * 로그인 화면으로 이동시킬 수 있다.
                 */
                .exceptionHandling(exception -> exception
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                request -> request.getRequestURI()
                                        .startsWith(request.getContextPath() + "/api/")
                        )
                )

                /*
                 * AuthorizationFilter보다 먼저 실행할 보조 필터를 추가한다.
                 *
                 * 이미 로그인한 사용자가 이후 비활성화된 경우에도
                 * 기존 세션을 이용해 API를 호출하지 못하도록 막는다.
                 */
                .addFilterBefore(new OncePerRequestFilter() {

                    /*
                     * 요청마다 한 번 실행되어 계정 상태를 다시 확인한다.
                     *
                     * 입력:
                     * - request: 현재 HTTP 요청
                     * - response: HTTP 응답 객체
                     * - chain: 다음 보안 필터로 요청을 전달하는 객체
                     *
                     * 처리:
                     * 1. SecurityContext에서 현재 인증 정보를 가져온다.
                     * 2. API 요청이며 로그인 사용자 요청인지 확인한다.
                     * 3. 로그인 계정이 아직 활성 상태인지 조회한다.
                     * 4. 비활성 계정이면 세션과 인증 정보를 제거한다.
                     * 5. 비활성 계정에는 401 응답을 반환한다.
                     * 6. 사용 가능한 계정이면 다음 필터로 요청을 전달한다.
                     *
                     * 반환:
                     * - 반환값은 없으며 요청 흐름을 다음 필터로 전달하거나 종료한다.
                     *
                     * 검증 이유:
                     * - 계정이 비활성화된 뒤에도 기존 로그인 세션이 남을 수 있다.
                     * - API 요청 시점에 계정 상태를 다시 확인해야 한다.
                     */
                    @Override
                    protected void doFilterInternal(
                            HttpServletRequest request,
                            HttpServletResponse response,
                            FilterChain chain
                    ) throws ServletException, IOException {

                        // 현재 요청의 인증 정보
                        Authentication authentication =
                                SecurityContextHolder.getContext().getAuthentication();

                        if (request.getRequestURI()
                                .startsWith(request.getContextPath() + "/api/")
                                && authentication != null
                                && authentication.isAuthenticated()
                                && !"anonymousUser".equals(authentication.getPrincipal())
                                && !userDetailsService.isAccountUsable(
                                authentication.getName()
                        )) {

                            // 세션이 존재하면 무효화하고 새 세션은 만들지 않음
                            if (request.getSession(false) != null) {
                                request.getSession(false).invalidate();
                            }

                            // 현재 요청의 인증 정보 제거
                            SecurityContextHolder.clearContext();

                            // 비활성 계정은 API 사용 불가
                            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                            return;
                        }

                        // 문제가 없으면 다음 보안 필터 또는 Controller로 요청 전달
                        chain.doFilter(request, response);
                    }
                }, AuthorizationFilter.class);

        return http.build();
    }
}
