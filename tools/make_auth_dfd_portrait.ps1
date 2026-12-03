Add-Type -AssemblyName System.Drawing
$w=1100;$h=1600;$bmp=New-Object Drawing.Bitmap($w,$h);$g=[Drawing.Graphics]::FromImage($bmp);$g.SmoothingMode='AntiAlias';$g.Clear([Drawing.Color]::White)
$title=New-Object Drawing.Font('Malgun Gothic',24,[Drawing.FontStyle]::Bold);$head=New-Object Drawing.Font('Malgun Gothic',13,[Drawing.FontStyle]::Bold);$font=New-Object Drawing.Font('Malgun Gothic',11);$small=New-Object Drawing.Font('Malgun Gothic',9)
$pen=New-Object Drawing.Pen([Drawing.Color]::FromArgb(55,65,81),2);$ap=New-Object Drawing.Pen([Drawing.Color]::DarkBlue,2)
$blue=[Drawing.Color]::FromArgb(221,235,247);$green=[Drawing.Color]::FromArgb(226,239,218);$orange=[Drawing.Color]::FromArgb(252,228,214);$gray=[Drawing.Color]::FromArgb(242,242,242)
function B($y,$hh,$t,$ls,$c){$r=New-Object Drawing.Rectangle(70,$y,960,$hh);$b=New-Object Drawing.SolidBrush($c);$g.FillRectangle($b,$r);$g.DrawRectangle($pen,$r);$g.DrawString($t,$head,[Drawing.Brushes]::Black,90,$y+10);$yy=$y+40;foreach($l in $ls){$g.DrawString($l,$font,[Drawing.Brushes]::Black,95,$yy);$yy+=22}}
function A($y,$label){$g.DrawLine($ap,550,$y,550,$y+32);$g.DrawLine($ap,550,$y+32,542,$y+22);$g.DrawLine($ap,550,$y+32,558,$y+22);$g.DrawString($label,$small,[Drawing.Brushes]::Black,575,$y+7)}
$g.DrawString('공통 인증 흐름 DFD',$title,[Drawing.Brushes]::Black,70,25);$g.DrawString('세션 기반 인증 · CSRF 보호 · Axios 비동기 요청 · 실제 파라미터 이동',$font,[Drawing.Brushes]::DimGray,75,65)
B 115 125 '1. 요청 화면 / 상태' @('LoginPage.jsx · ProfilePage.jsx · session.jsx · access.jsx','React Controller: LoginReactController','사용자 입력 또는 화면 진입') $blue
A 240 '화면 이벤트'
B 272 170 '2. React API 계층' @('authApi.js · common/api/apiClient.js','Axios 요청 Interceptor: CSRF 토큰·세션 쿠키 포함','Axios 응답 Interceptor: 401·403·404 공통 처리') $green
A 442 'GET /api/csrf 또는 업무 인증 요청'
B 474 145 '3. CSRF 토큰 조회' @('auth.controller.CsrfRestController','GET /api/csrf','응답: CSRF 토큰 · 로그인 전 접근 허용') $orange
A 629 'CSRF 토큰 저장'
B 661 190 '4. 로그인 요청' @('POST /api/login','Form Data: login_id, password','Content-Type: application/x-www-form-urlencoded','요청 헤더: CSRF 토큰') $green
A 871 'Spring Security formLogin'
B 903 180 '5. Spring Security 인증' @('com.feedbridge.security.config.SecurityConfig','usernameParameter("login_id")','세션 생성 · 역할 확인 · CSRF 보호') $orange
A 1103 'login_id로 계정 조회'
B 1135 190 '6. 인증 서비스·저장소·DB' @('auth.service.CustomUserDetailsService','auth.repository.AccountRepository · BusinessRepository','auth.entity.Account · Business','accounts / businesses 테이블','password와 password_hash 비교 · is_active 확인') $gray
A 1345 '인증 결과'
B 1377 145 '7. 인증 결과·사용자 정보 응답' @('성공: GET /api/auth/me → auth.controller.AuthRestController','응답: auth.dto.LoginUserResponse','password·password_hash는 응답에 포함하지 않음') $blue
$g.DrawString('성공 → session.jsx 상태 저장 → access.jsx 역할 확인 → ProfilePage.jsx 또는 역할별 화면',$small,[Drawing.Brushes]::Black,90,1545)
$g.DrawString('실패: 401 Unauthorized · 권한 부족/소속 오류: 403 Forbidden · 대상 없음: 404 Not Found',$small,[Drawing.Brushes]::Black,90,1570)
$out='C:\FeedBridge\common-auth-dfd.png';$bmp.Save($out,[Drawing.Imaging.ImageFormat]::Png);$g.Dispose();$bmp.Dispose();$out
