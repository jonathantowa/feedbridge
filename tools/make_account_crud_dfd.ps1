Add-Type -AssemblyName System.Drawing
$W=1200;$H=1600;$font=New-Object Drawing.Font('Malgun Gothic',10);$head=New-Object Drawing.Font('Malgun Gothic',13,[Drawing.FontStyle]::Bold);$title=New-Object Drawing.Font('Malgun Gothic',22,[Drawing.FontStyle]::Bold);$small=New-Object Drawing.Font('Malgun Gothic',9);$p=New-Object Drawing.Pen([Drawing.Color]::FromArgb(55,65,81),2);$a=New-Object Drawing.Pen([Drawing.Color]::DarkBlue,2);$c1=[Drawing.Color]::FromArgb(219,238,230);$c2=[Drawing.Color]::FromArgb(221,235,247);$c3=[Drawing.Color]::FromArgb(255,242,204);$c4=[Drawing.Color]::FromArgb(242,242,242);$c5=[Drawing.Color]::FromArgb(252,228,214)
function Txt($g,$x,$y,$s,$f=$font){$g.DrawString($s,$f,[Drawing.Brushes]::Black,$x,$y)}
function Box($g,$x,$y,$ww,$hh,$t,$ls,$col){$r=New-Object Drawing.Rectangle($x,$y,$ww,$hh);$g.FillRectangle((New-Object Drawing.SolidBrush($col)),$r);$g.DrawRectangle($p,$r);Txt $g ($x+12) ($y+10) $t $head;$yy=$y+40;foreach($v in $ls){Txt $g ($x+12) $yy $v;$yy+=21}}
function Arr($g,$x1,$y1,$x2,$y2,$s,$lx,$ly){$g.DrawLine($a,$x1,$y1,$x2,$y2);$ang=[Math]::Atan2($y2-$y1,$x2-$x1);$co=[Math]::Cos($ang);$si=[Math]::Sin($ang);$ax=$x2-10*$co;$ay=$y2-10*$si;$g.DrawLine($a,$x2,$y2,$ax+5*$si,$ay-5*$co);$g.DrawLine($a,$x2,$y2,$ax-5*$si,$ay+5*$co);if($s){Txt $g $lx $ly $s $small}}
function MakeA($n,$op,$page,$method,$url,$params,$result){$params=[regex]::Replace($params,', ',"`n");$bmp=New-Object Drawing.Bitmap($W,$H);$g=[Drawing.Graphics]::FromImage($bmp);$g.SmoothingMode='AntiAlias';$g.Clear([Drawing.Color]::White);Txt $g 45 25 "$n. 계정 관리 DFD - $op" $title;Txt $g 48 62 '요청·응답·파라미터·클래스·데이터 저장소' $font
Box $g 45 120 300 145 '사용자 / React 화면' @($page,'React Controller: MasterReactController','사용자 조작','세션 사용자 상태: session.jsx') $c1
Box $g 420 120 335 160 'Axios API 계층' @('common/api/apiClient.js','Axios 요청 Interceptor','CSRF 헤더 + 세션 쿠키','Axios 응답 Interceptor: 401/403/404') $c2
Box $g 830 120 320 170 '요청 정보' @($method+' '+$url,'파라미터:',$params,'응답:',$result) $c3
Arr $g 345 190 420 190 '화면 요청' 355 165;Arr $g 755 205 830 205 'API 계약' 765 180
Box $g 45 390 300 180 'SecurityConfig' @('세션 인증','MASTER 권한 확인','CSRF 보호','권한 부족 → 403','미인증 → 401') $c5
Box $g 420 390 335 180 'master.controller.AccountRestController' @($method+' '+$url,'요청 처리','AccountsDto 사용','응답 반환') $c2
Box $g 830 390 320 180 'master.service.AccountService' @('계정 정보 처리','login_id 중복 확인','Business 소속 확인','PasswordEncoder 해시 처리','is_active 정책 적용') $c1
Arr $g 195 265 195 390 '세션·CSRF 검증' 210 320;Arr $g 345 480 420 480 '인증된 요청' 355 455;Arr $g 755 480 830 480 '서비스 호출' 765 455
Box $g 45 690 300 220 'auth.entity.Account' @('account_id (PK)','business_id (FK, MASTER는 NULL)','login_id','password_hash','role','is_active','created_at / updated_at') $c4
Box $g 420 690 335 220 'auth.repository.AccountRepository' @('계정 조회·저장','login_id 중복 조회','account_id 조회','Business 소속 조건 조회','Account Entity 전달') $c4
Box $g 830 690 320 220 'accounts 테이블' @('account_id NUMBER(19)','business_id NUMBER(19)','login_id VARCHAR2','password_hash VARCHAR2','role / is_active','created_at / updated_at') $c3
Arr $g 990 570 990 690 'Account Entity' 1000 625;Arr $g 755 800 830 800 'Repository' 765 775;Arr $g 420 800 345 800 'Entity 변환' 350 775
Box $g 45 1015 300 160 'auth.entity.Business' @('business_id (PK)','business_name','is_active','BUSINESS 계정 소속 확인') $c4
Box $g 420 1015 335 160 'auth.repository.BusinessRepository' @('사업자 조회','business_id 확인','소속 사업자 활성 상태 확인') $c4
Box $g 830 1015 320 160 'businesses 테이블' @('business_id','business_name','is_active','계정 소속 사업자') $c3
Arr $g 990 910 990 1015 'business_id' 1000 955;Arr $g 755 1095 830 1095 '소속 확인' 765 1070
Box $g 45 1245 1105 180 '처리 결과' @($result,'성공: AccountsDto → Axios 응답 Interceptor → '+$page,'LoginUserResponse에는 비밀번호 정보 미포함','실패: 401 인증 / 403 권한·소속 / 404 대상 없음 / 409 중복') $c1
Arr $g 990 1175 990 1245 '조회·저장 결과' 1000 1200
Txt $g 45 1480 '주요 데이터 흐름' $head;Txt $g 65 1515 $params $font;Txt $g 65 1545 'Account Entity ↔ AccountRepository ↔ accounts 테이블' $font;Txt $g 65 1575 'Business Entity ↔ BusinessRepository ↔ businesses 테이블' $font
$path="C:\FeedBridge\account-$n-$op.png";$bmp.Save($path,[Drawing.Imaging.ImageFormat]::Png);$g.Dispose();$bmp.Dispose()}
MakeA 1 '목록 조회' 'AccountListPage.jsx' 'GET' '/api/accounts' 'Query: 없음 또는 loginId, role, businessId, isActive' 'AccountsDto 목록'
MakeA 2 '상세 조회' 'AccountDetailPage.jsx' 'GET' '/api/accounts/{accountId}' 'Path: accountId' 'AccountsDto 1건'
MakeA 3 '등록' 'AccountFormPage.jsx' 'POST' '/api/accounts' 'Body: business_id, login_id, password, role, is_active' 'AccountsDto 등록 결과'
MakeA 4 '수정' 'AccountFormPage.jsx' 'PUT' '/api/accounts/{accountId}' 'Path: accountId; Body: login_id, password, role, is_active, business_id' 'AccountsDto 수정 결과'
MakeA 5 '비활성화' 'AccountDetailPage.jsx' 'PATCH' '/api/accounts/{accountId}/deactivate' 'Path: accountId' 'is_active = N 결과'
MakeA 6 '검색' 'AccountListPage.jsx' 'GET' '/api/accounts' 'Query: loginId, role, businessId, isActive' '검색 AccountsDto 목록'
MakeA 7 'MASTER 권한·중복·소속 검증' 'AccountFormPage.jsx / AccountListPage.jsx' 'POST·PUT·GET' '/api/accounts' 'role=MASTER; login_id; business_id' '성공 또는 403·409'
