Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.Drawing.Common -ErrorAction SilentlyContinue

$w=1600; $h=1100
$bmp = New-Object System.Drawing.Bitmap($w,$h)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.Clear([System.Drawing.Color]::White)

$fontTitle = New-Object System.Drawing.Font('Malgun Gothic',24,[System.Drawing.FontStyle]::Bold)
$fontHead = New-Object System.Drawing.Font('Malgun Gothic',13,[System.Drawing.FontStyle]::Bold)
$font = New-Object System.Drawing.Font('Malgun Gothic',11)
$fontSmall = New-Object System.Drawing.Font('Malgun Gothic',9)
$pen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(55,65,81),2)
$arrow = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(31,78,121),2)
$arrow.EndCap=[System.Drawing.Drawing2D.LineCap]::Triangle
$blue=[System.Drawing.Color]::FromArgb(221,235,247)
$green=[System.Drawing.Color]::FromArgb(226,239,218)
$orange=[System.Drawing.Color]::FromArgb(252,228,214)
$gray=[System.Drawing.Color]::FromArgb(242,242,242)

function Box($x,$y,$ww,$hh,$title,$lines,$color) {
  $r=New-Object System.Drawing.Rectangle($x,$y,$ww,$hh)
  $b=New-Object System.Drawing.SolidBrush($color); $g.FillRectangle($b,$r); $g.DrawRectangle($pen,$r)
  $g.DrawString($title,$fontHead,[System.Drawing.Brushes]::Black,$x+10,$y+8)
  $yy=$y+34
  foreach($line in $lines){$g.DrawString($line,$font,[System.Drawing.Brushes]::Black,$x+10,$yy);$yy+=22}
}
function Arrow($x1,$y1,$x2,$y2,$label,$lx,$ly){
  $g.DrawLine($arrow,$x1,$y1,$x2,$y2)
  $ang=[Math]::Atan2($y2-$y1,$x2-$x1); $len=10; $wid=5
  $c=[Math]::Cos($ang); $s=[Math]::Sin($ang)
  $ax=$x2-$len*$c; $ay=$y2-$len*$s
  $g.DrawLine($arrow,$x2,$y2,$ax+$wid*$s,$ay-$wid*$c)
  $g.DrawLine($arrow,$x2,$y2,$ax-$wid*$s,$ay+$wid*$c)
  if($label){$g.DrawString($label,$fontSmall,[System.Drawing.Brushes]::Black,$lx,$ly)}
}

$g.DrawString('공통 인증 흐름 DFD', $fontTitle, [System.Drawing.Brushes]::Black, 35, 22)
$g.DrawString('세션 기반 인증 · CSRF 보호 · Axios 비동기 요청 · 실제 파라미터 이동', $font, [System.Drawing.Brushes]::DimGray, 40, 62)

Box 35 125 245 150 '웹페이지 / 상태' @('LoginPage.jsx','ProfilePage.jsx','session.jsx','access.jsx') $blue
Box 330 115 280 170 '웹 API 계층' @('authApi.js','common/api/apiClient.js','Axios 요청 Interceptor','Axios 응답 Interceptor') $green
Box 670 95 300 210 'Spring Security' @('security.config.SecurityConfig','formLogin / formLogout','usernameParameter: login_id','세션·CSRF·역할 검사') $orange
Box 1030 75 250 150 '인증 서비스' @('auth.service','CustomUserDetailsService','login_id 계정 조회','PasswordEncoder 검증') $blue
Box 1330 75 230 150 '저장소 / 엔티티' @('AccountRepository','BusinessRepository','Account','Business') $gray

Box 1030 270 250 130 '인증 Controller' @('auth.controller.AuthController','GET /api/auth/me','LoginUserResponse') $blue
Box 1330 270 230 130 'DB 테이블' @('accounts','businesses','password_hash','role / is_active','business_id') $gray

Box 35 430 245 145 'CSRF 토큰 조회' @('GET /api/csrf','CsrfController','응답: CSRF 토큰','로그인 전 접근 허용') $orange
Box 330 430 280 180 '로그인 요청' @('POST /api/login','Form Data:','login_id','password','Content-Type: application/x-www-form-urlencoded') $green
Box 670 430 300 150 '세션 사용자 조회' @('GET /api/auth/me','세션 쿠키 포함','응답: LoginUserResponse','비밀번호 정보 제외') $blue
Box 1030 450 250 130 '로그아웃' @('POST /api/logout','세션 종료','Request Body 없음','CSRF 헤더 포함') $orange
Box 1330 450 230 130 '오류 처리' @('401 Unauthorized','403 Forbidden','404 Not Found','응답: 오류 메시지') $gray

Arrow 280 190 330 190 '화면 이벤트' 285 165
Arrow 610 160 670 160 '' 0 0
Arrow 970 160 1030 150 '' 0 0
Arrow 1280 150 1330 150 '' 0 0
Arrow 1445 225 1445 270 '' 0 0
Arrow 1330 335 1280 335 '' 0 0
Arrow 1030 335 970 335 '' 0 0
Arrow 670 335 610 335 '' 0 0
Arrow 330 335 280 335 '' 0 0

Arrow 280 500 330 500 '' 0 0
Arrow 610 500 670 500 '' 0 0
Arrow 610 540 670 540 '' 0 0
Arrow 970 205 1030 205 '' 0 0
Arrow 670 520 1030 520 '' 0 0
Arrow 1280 520 1330 520 '' 0 0
Arrow 1030 515 970 515 '' 0 0

$g.DrawString('요청·응답 데이터 규칙', $fontHead, [System.Drawing.Brushes]::Black, 35, 670)
$g.DrawString('• 로그인 요청: login_id, password (폼 데이터)   • 인증 조회 응답: LoginUserResponse   • password / password_hash는 로그인 사용자 응답에 포함하지 않음', $fontSmall, [System.Drawing.Brushes]::Black, 55, 705)
$g.DrawString('• Account 조회: login_id → accounts.account_id, business_id, role, is_active, password_hash   • Business 조회: business_id → businesses.business_id, is_active', $fontSmall, [System.Drawing.Brushes]::Black, 55, 730)
$g.DrawString('• 401: 미인증·세션 만료   • 403: 역할 권한 부족 또는 다른 사업자 소속   • 404: 대상 데이터 없음   • Axios 응답 Interceptor가 공통 처리', $fontSmall, [System.Drawing.Brushes]::Black, 55, 755)

$g.DrawString('인증 흐름 요약', $fontHead, [System.Drawing.Brushes]::Black, 35, 810)
$g.DrawString('LoginPage.jsx → authApi.js → apiClient.js / Axios Interceptor → SecurityConfig → CustomUserDetailsService → AccountRepository / BusinessRepository → DB → LoginUserResponse → session.jsx / access.jsx → 화면', $fontSmall, [System.Drawing.Brushes]::Black, 55, 845)
$g.DrawString('※ API 요청은 React 화면 이동과 분리된 Axios 비동기 요청이므로 브라우저 주소창은 변경되지 않습니다. 페이지·클래스·파라미터는 현재 확정된 명세만 표시했습니다.', $fontSmall, [System.Drawing.Brushes]::DimGray, 55, 885)

$out='C:\FeedBridge\common-auth-dfd.png'; $bmp.Save($out,[System.Drawing.Imaging.ImageFormat]::Png); $g.Dispose(); $bmp.Dispose(); Write-Output $out
