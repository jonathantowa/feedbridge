Add-Type -AssemblyName System.Drawing
$w=1400;$h=1900;$bmp=New-Object Drawing.Bitmap($w,$h);$g=[Drawing.Graphics]::FromImage($bmp);$g.SmoothingMode='AntiAlias';$g.Clear([Drawing.Color]::White)
$title=New-Object Drawing.Font('Malgun Gothic',25,[Drawing.FontStyle]::Bold);$head=New-Object Drawing.Font('Malgun Gothic',12,[Drawing.FontStyle]::Bold);$font=New-Object Drawing.Font('Malgun Gothic',10);$small=New-Object Drawing.Font('Malgun Gothic',9)
$line=New-Object Drawing.Pen([Drawing.Color]::FromArgb(55,65,81),2);$flow=New-Object Drawing.Pen([Drawing.Color]::FromArgb(31,78,121),2)
$ext=[Drawing.Color]::FromArgb(219,238,230);$proc=[Drawing.Color]::FromArgb(221,235,247);$store=[Drawing.Color]::FromArgb(255,242,204);$data=[Drawing.Color]::FromArgb(242,242,242);$err=[Drawing.Color]::FromArgb(252,228,214)
function T($x,$y,$text,$f=$font){$g.DrawString($text,$f,[Drawing.Brushes]::Black,$x,$y)}
function Ext($x,$y,$ww,$hh,$t,$ls){$r=New-Object Drawing.Rectangle($x,$y,$ww,$hh);$g.FillRectangle((New-Object Drawing.SolidBrush($ext)),$r);$g.DrawRectangle($line,$r);T ($x+12) ($y+10) $t $head;$yy=$y+40;foreach($s in $ls){T ($x+12) $yy $s;$yy+=20}}
function Proc($x,$y,$ww,$hh,$t,$ls,$c=$proc){$r=New-Object Drawing.Rectangle($x,$y,$ww,$hh);$g.FillRectangle((New-Object Drawing.SolidBrush($c)),$r);$g.DrawRectangle($line,$r);T ($x+12) ($y+10) $t $head;$yy=$y+40;foreach($s in $ls){T ($x+12) $yy $s;$yy+=20}}
function Store($x,$y,$ww,$hh,$t,$ls){$r=New-Object Drawing.Rectangle($x,$y,$ww,$hh);$g.FillRectangle((New-Object Drawing.SolidBrush($store)),$r);$g.DrawRectangle($line,$r);$g.DrawLine($line,$x,$y+12,$x+$ww,$y+12);T ($x+12) ($y+18) $t $head;$yy=$y+48;foreach($s in $ls){T ($x+12) $yy $s;$yy+=20}}
function Arr($x1,$y1,$x2,$y2,$label,$lx,$ly){$g.DrawLine($flow,$x1,$y1,$x2,$y2);$a=[Math]::Atan2($y2-$y1,$x2-$x1);$c=[Math]::Cos($a);$s=[Math]::Sin($a);$len=11;$wid=5;$ax=$x2-$len*$c;$ay=$y2-$len*$s;$g.DrawLine($flow,$x2,$y2,$ax+$wid*$s,$ay-$wid*$c);$g.DrawLine($flow,$x2,$y2,$ax-$wid*$s,$ay+$wid*$c);if($label){T $lx $ly $label $small}}

T 45 25 '공통 인증 흐름 DFD' $title;T 48 65 '요청·응답·파라미터·클래스·데이터 저장소를 구분한 구조도' $font

Ext 45 130 260 135 '사용자' @('로그인 입력','화면 진입','로그아웃 선택')
Ext 45 385 260 150 'React 웹페이지' @('LoginPage.jsx','ProfilePage.jsx','LoginReactController','session.jsx · access.jsx')
Proc 390 130 330 150 'P1. CSRF 토큰 조회' @('authApi.js / apiClient.js','GET /api/csrf','auth.controller.CsrfRestController','응답: CSRF 토큰') $proc
Proc 390 385 330 185 'P2. Axios 요청 처리' @('common/api/apiClient.js','Axios 요청 Interceptor','CSRF 토큰을 요청 헤더에 포함','세션 쿠키 포함','로그인 요청 데이터 전달') $proc
Proc 390 665 330 190 'P3. Spring Security 인증' @('com.feedbridge.security.config.SecurityConfig','formLogin / usernameParameter','login_id로 인증 시작','세션 생성 · CSRF 보호','role 권한 확인') $proc
Proc 390 950 330 170 'P4. 로그인 사용자 조회' @('auth.controller.AuthRestController','GET /api/auth/me','현재 세션 계정·사업자 조회','LoginUserResponse 반환') $proc
Proc 390 1225 330 170 'P5. Axios 응답 처리' @('Axios 응답 Interceptor','401 / 403 / 404 공통 처리','성공 응답 전달','오류 메시지 전달') $err

Store 835 360 270 210 'D1. accounts' @('account_id','business_id','login_id','password_hash','role','is_active')
Store 1120 360 230 160 'D2. businesses' @('business_id','business_number','business_name','is_active')
Proc 835 665 270 190 '인증 서비스' @('auth.service.CustomUserDetailsService','auth.repository.AccountRepository','login_id 계정 조회','PasswordEncoder 검증','Account Entity') $data
Proc 1120 665 230 190 '사업자 조회' @('auth.repository.BusinessRepository','Business Entity','business_id 조회','소속 사업자 활성 상태 확인') $data
Ext 835 950 515 150 '응답·오류 결과' @('LoginUserResponse: 비밀번호 정보 제외','401: 미인증·로그인 실패','403: 역할 권한·소속 오류','404: 대상 데이터 없음')

Arr 305 195 390 195 '화면 진입' 315 175
Arr 305 445 390 445 'CSRF·로그인·로그아웃 요청' 310 420
Arr 555 280 555 385 'CSRF 토큰' 570 325
Arr 555 570 555 665 'POST /api/login' 570 610
Arr 720 760 835 760 'login_id' 750 735
Arr 720 815 835 815 'password → 해시 비교' 735 840
Arr 970 665 970 570 'Account Entity' 985 605
Arr 1100 760 1120 760 'business_id' 1015 735
Arr 1205 570 1205 665 'Business Entity' 1215 605
Arr 720 1035 835 1035 '계정 조회 결과' 735 1010
Arr 720 1035 1120 1035 '사업자 조회 결과' 900 1010
Arr 555 1120 555 1225 '인증 성공 → /api/auth/me' 570 1160
Arr 720 1305 835 1015 '' 0 0
Arr 720 1305 835 1050 '' 0 0
Arr 45 205 390 205 'CSRF 요청' 130 180

T 45 1550 '주요 데이터 흐름' $head
T 65 1585 '로그인 Form Data: login_id, password' $font
T 65 1610 '인증 조회: login_id → accounts.account_id / password_hash / role / business_id / is_active' $font
T 65 1635 '소속 확인: accounts.business_id → businesses.business_id / businesses.is_active' $font
T 65 1660 '응답: LoginUserResponse (password·password_hash 미포함)' $font
T 65 1685 'Axios 요청 Interceptor: CSRF 토큰 헤더 + 세션 쿠키 / 응답 Interceptor: 401·403·404 공통 처리' $font
T 45 1745 '인증 URL' $head
T 65 1780 'GET /api/csrf    POST /api/login    POST /api/logout    GET /api/auth/me' $font
T 45 1840 '※ API 요청은 React 화면 이동과 분리된 Axios 비동기 요청이므로 브라우저 주소창은 변경되지 않습니다.' $small

$out='C:\FeedBridge\common-auth-dfd.png';$bmp.Save($out,[Drawing.Imaging.ImageFormat]::Png);$g.Dispose();$bmp.Dispose();$out
