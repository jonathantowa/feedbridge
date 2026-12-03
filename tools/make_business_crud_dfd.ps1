Add-Type -AssemblyName System.Drawing
$W=1200;$H=1600;$font=New-Object Drawing.Font('Malgun Gothic',10);$head=New-Object Drawing.Font('Malgun Gothic',13,[Drawing.FontStyle]::Bold);$title=New-Object Drawing.Font('Malgun Gothic',22,[Drawing.FontStyle]::Bold);$small=New-Object Drawing.Font('Malgun Gothic',9);$p=New-Object Drawing.Pen([Drawing.Color]::FromArgb(55,65,81),2);$a=New-Object Drawing.Pen([Drawing.Color]::DarkBlue,2);$c1=[Drawing.Color]::FromArgb(219,238,230);$c2=[Drawing.Color]::FromArgb(221,235,247);$c3=[Drawing.Color]::FromArgb(255,242,204);$c4=[Drawing.Color]::FromArgb(242,242,242);$c5=[Drawing.Color]::FromArgb(252,228,214)
function Txt($g,$x,$y,$s,$f=$font){$g.DrawString($s,$f,[Drawing.Brushes]::Black,$x,$y)}
function Box($g,$x,$y,$ww,$hh,$t,$ls,$col){$r=New-Object Drawing.Rectangle($x,$y,$ww,$hh);$g.FillRectangle((New-Object Drawing.SolidBrush($col)),$r);$g.DrawRectangle($p,$r);Txt $g ($x+12) ($y+10) $t $head;$yy=$y+40;foreach($v in $ls){Txt $g ($x+12) $yy $v;$yy+=21}}
function Arr($g,$x1,$y1,$x2,$y2,$s,$lx,$ly){$g.DrawLine($a,$x1,$y1,$x2,$y2);$ang=[Math]::Atan2($y2-$y1,$x2-$x1);$co=[Math]::Cos($ang);$si=[Math]::Sin($ang);$ax=$x2-10*$co;$ay=$y2-10*$si;$g.DrawLine($a,$x2,$y2,$ax+5*$si,$ay-5*$co);$g.DrawLine($a,$x2,$y2,$ax-5*$si,$ay+5*$co);if($s){Txt $g $lx $ly $s $small}}
function Make($n,$op,$page,$method,$url,$params,$result,$service){$bmp=New-Object Drawing.Bitmap($W,$H);$g=[Drawing.Graphics]::FromImage($bmp);$g.SmoothingMode='AntiAlias';$g.Clear([Drawing.Color]::White);Txt $g 45 25 "$n. 사업자 관리 DFD - $op" $title;Txt $g 48 62 '요청·응답·파라미터·클래스·데이터 저장소' $font
Box $g 45 120 300 145 '사용자 / React 화면' @($page,'React Controller: MasterReactController','사용자 조작','세션 사용자 상태: session.jsx') $c1
Box $g 420 120 335 160 'Axios API 계층' @('common/api/apiClient.js','Axios 요청 Interceptor','CSRF 헤더 + 세션 쿠키','Axios 응답 Interceptor: 401/403/404') $c2
Box $g 830 120 320 170 '요청 정보' @($method+' '+$url,'파라미터:',$params,'응답:',$result) $c3
Arr $g 345 190 420 190 '화면 요청' 355 165;Arr $g 755 205 830 205 'API 계약' 765 180
Box $g 45 390 300 180 'SecurityConfig' @('세션 인증','MASTER 권한 확인','CSRF 보호','권한 부족 → 403','미인증 → 401') $c5
Box $g 420 390 335 180 'master.controller.BusinessRestController' @($method+' '+$url,'요청 처리','BusinessesDto 사용','응답 반환') $c2
Box $g 830 390 320 180 'master.service.BusinessService' @('사업자 정보 처리','business_number 중복 확인','요청 대상 검증','is_active 정책 적용') $c1
Arr $g 195 265 195 390 '세션·CSRF 검증' 210 320;Arr $g 345 480 420 480 '인증된 요청' 355 455;Arr $g 755 480 830 480 '서비스 호출' 765 455
Box $g 45 690 300 205 'auth.entity.Business' @('business_id (PK)','business_number','business_name','contact_number','address','is_active','created_at / updated_at') $c4
Box $g 420 690 335 205 'auth.repository.BusinessRepository' @('사업자 조회·저장','ID 또는 검색 조건 조회','business_number 중복 조회','Business Entity 전달') $c4
Box $g 830 690 320 205 'businesses 테이블' @('business_id NUMBER(19)','business_number VARCHAR2','business_name VARCHAR2','contact_number / address','is_active CHAR(1)','created_at / updated_at') $c3
Arr $g 990 570 990 690 'Business Entity' 1000 625;Arr $g 755 790 830 790 'Repository' 765 765;Arr $g 420 790 345 790 'Entity 변환' 350 765
Box $g 45 1015 1105 185 '처리 결과' @($result,'성공: BusinessesDto → Axios 응답 Interceptor → '+$page,'실패: 401 인증 오류 / 403 권한·소속 오류 / 404 대상 없음 / 409 중복 오류') $c1
Arr $g 990 895 990 1015 '조회·저장 결과' 1000 940;Arr $g 420 1200 420 1300 '응답 데이터' 435 1240
Txt $g 45 1300 '주요 데이터 흐름' $head;Txt $g 65 1340 $params $font;Txt $g 65 1370 'Business Entity ↔ BusinessRepository ↔ businesses 테이블' $font;Txt $g 65 1400 '응답 DTO: master.dto.BusinessesDto' $font;Txt $g 65 1430 '비활성화는 물리 삭제가 아니라 is_active = ''N'' 처리' $font;Txt $g 65 1460 'ID는 기본키 식별용이며 수정하지 않음' $font
$path="C:\FeedBridge\business-$n-$op.png";$bmp.Save($path,[Drawing.Imaging.ImageFormat]::Png);$g.Dispose();$bmp.Dispose()}
Make 1 '목록 조회' 'BusinessListPage.jsx' 'GET' '/api/businesses' 'Query: 없음(전체 목록)' 'BusinessesDto 목록' 'BusinessService'
Make 2 '상세 조회' 'BusinessDetailPage.jsx' 'GET' '/api/businesses/{businessId}' 'Path: businessId' 'BusinessesDto 1건' 'BusinessService'
Make 3 '등록' 'BusinessFormPage.jsx' 'POST' '/api/businesses' 'Body: business_number, business_name, contact_number, address, is_active' 'BusinessesDto 등록 결과' 'BusinessService'
Make 4 '수정' 'BusinessFormPage.jsx' 'PUT' '/api/businesses/{businessId}' 'Path: businessId; Body: business_number, business_name, contact_number, address' 'BusinessesDto 수정 결과' 'BusinessService'
Make 5 '비활성화' 'BusinessDetailPage.jsx' 'PATCH' '/api/businesses/{businessId}/deactivate' 'Path: businessId' 'is_active = N 결과' 'BusinessService'
Make 6 '검색' 'BusinessListPage.jsx' 'GET' '/api/businesses' 'Query: businessNumber, businessName, contactNumber' '검색 BusinessesDto 목록' 'BusinessService'
Make 7 'MASTER 권한·중복 검증' 'BusinessFormPage.jsx / BusinessListPage.jsx' 'POST·PUT·GET' '/api/businesses' 'role=MASTER; business_number' '성공 또는 403·409' 'BusinessService'
