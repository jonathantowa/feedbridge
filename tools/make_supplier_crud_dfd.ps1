Add-Type -AssemblyName System.Drawing
$W=1200;$H=1600;$font=New-Object Drawing.Font('Malgun Gothic',10);$head=New-Object Drawing.Font('Malgun Gothic',13,[Drawing.FontStyle]::Bold);$title=New-Object Drawing.Font('Malgun Gothic',22,[Drawing.FontStyle]::Bold);$small=New-Object Drawing.Font('Malgun Gothic',9);$p=New-Object Drawing.Pen([Drawing.Color]::FromArgb(55,65,81),2);$a=New-Object Drawing.Pen([Drawing.Color]::DarkBlue,2);$c1=[Drawing.Color]::FromArgb(219,238,230);$c2=[Drawing.Color]::FromArgb(221,235,247);$c3=[Drawing.Color]::FromArgb(255,242,204);$c4=[Drawing.Color]::FromArgb(242,242,242);$c5=[Drawing.Color]::FromArgb(252,228,214)
function Txt($g,$x,$y,$s,$f=$font){$g.DrawString($s,$f,[Drawing.Brushes]::Black,$x,$y)}
function Box($g,$x,$y,$ww,$hh,$t,$ls,$col){$r=New-Object Drawing.Rectangle($x,$y,$ww,$hh);$g.FillRectangle((New-Object Drawing.SolidBrush($col)),$r);$g.DrawRectangle($p,$r);Txt $g ($x+12) ($y+10) $t $head;$yy=$y+40;foreach($v in $ls){Txt $g ($x+12) $yy $v;$yy+=21}}
function Arr($g,$x1,$y1,$x2,$y2,$s,$lx,$ly){$g.DrawLine($a,$x1,$y1,$x2,$y2);$ang=[Math]::Atan2($y2-$y1,$x2-$x1);$co=[Math]::Cos($ang);$si=[Math]::Sin($ang);$ax=$x2-10*$co;$ay=$y2-10*$si;$g.DrawLine($a,$x2,$y2,$ax+5*$si,$ay-5*$co);$g.DrawLine($a,$x2,$y2,$ax-5*$si,$ay+5*$co);if($s){Txt $g $lx $ly $s $small}}
function MakeS($n,$op,$page,$method,$url,$params,$result){$params=[regex]::Replace($params,', ',"`n");$bmp=New-Object Drawing.Bitmap($W,$H);$g=[Drawing.Graphics]::FromImage($bmp);$g.SmoothingMode='AntiAlias';$g.Clear([Drawing.Color]::White);Txt $g 45 25 "$n. 공급업체 관리 DFD - $op" $title;Txt $g 48 62 '요청·응답·파라미터·클래스·데이터 저장소' $font
Box $g 45 120 300 145 '사용자 / React 화면' @($page,'React Controller: SupplierReactController','사용자 조작','세션 사용자 상태: session.jsx') $c1
Box $g 420 120 335 160 'Axios API 계층' @('common/api/apiClient.js','Axios 요청 Interceptor','CSRF 헤더 + 세션 쿠키','Axios 응답 Interceptor: 401/403/404') $c2
Box $g 830 120 320 170 '요청 정보' @($method+' '+$url,'응답:',$result) $c3
Arr $g 345 190 420 190 '화면 요청' 355 165;Arr $g 755 205 830 205 'API 계약' 765 180
Box $g 45 390 300 180 'SecurityConfig' @('세션 인증','BUSINESS·MASTER 권한','CSRF 보호','소속 불일치 → 403','미인증 → 401') $c5
Box $g 420 390 335 180 'supplier.controller.SupplierRestController' @($method+' '+$url,'요청 처리','SuppliersDto 사용','응답 반환') $c2
Box $g 830 390 320 180 'supplier.service.SupplierService' @('공급업체 정보 처리','로그인 계정 business_id 확인','공급업체 business_id 소속 검증','is_active 정책 적용') $c1
Arr $g 195 265 195 390 '세션·CSRF 검증' 210 320;Arr $g 345 480 420 480 '인증된 요청' 355 455;Arr $g 755 480 830 480 '서비스 호출' 765 455
Box $g 45 690 300 205 'supplier.entity.Supplier' @('supplier_id (PK)','business_id (FK)','supplier_name','contact_number','address','is_active','created_at / updated_at') $c4
Box $g 420 690 335 205 'supplier.repository.SupplierRepository' @('사업자별 공급업체 조회','supplier_id 조회','공급업체 저장','business_id 조건 조회','Supplier Entity 전달') $c4
Box $g 830 690 320 205 'suppliers 테이블' @('supplier_id NUMBER(19)','business_id NUMBER(19)','supplier_name VARCHAR2','contact_number / address','is_active CHAR(1)','created_at / updated_at') $c3
Arr $g 990 570 990 690 'Supplier Entity' 1000 625;Arr $g 755 790 830 790 'Repository' 765 765;Arr $g 420 790 345 790 'Entity 변환' 350 765
Box $g 45 1015 300 160 'auth.entity.Business' @('business_id (PK)','business_name','is_active','소속 사업자 확인') $c4
Box $g 420 1015 335 160 'auth.repository.BusinessRepository' @('사업자 조회','business_id 확인','사업자 활성 상태 확인') $c4
Box $g 830 1015 320 160 'businesses 테이블' @('business_id','business_name','is_active','공급업체 소속 기준') $c3
Arr $g 990 900 990 1015 'business_id' 1000 955;Arr $g 755 1095 830 1095 '소속 확인' 765 1070
Box $g 45 1245 1105 180 '처리 결과' @($result,'성공: SuppliersDto → Axios 응답 Interceptor → '+$page,'삭제 요청은 물리 삭제가 아닌 is_active = N','실패: 401 인증 / 403 권한·소속 / 404 대상 없음') $c1
Arr $g 990 1175 990 1245 '조회·저장 결과' 1000 1200
Txt $g 45 1480 '주요 데이터 흐름' $head;Txt $g 65 1515 $params $font;Txt $g 65 1545 'Supplier Entity ↔ SupplierRepository ↔ suppliers 테이블' $font;Txt $g 65 1575 'Business Entity ↔ BusinessRepository ↔ businesses 테이블' $font
$path="C:\FeedBridge\supplier-$n-$op.png";$bmp.Save($path,[Drawing.Imaging.ImageFormat]::Png);$g.Dispose();$bmp.Dispose()}
MakeS 1 '목록 조회' 'SupplierListPage.jsx' 'GET' '/api/suppliers' 'Query: supplierName, contactNumber, isActive; business_id는 세션 사용' 'SuppliersDto 목록'
MakeS 2 '상세 조회' 'SupplierDetailPage.jsx' 'GET' '/api/suppliers/{supplierId}' 'Path: supplierId; 세션 business_id 소속 검증' 'SuppliersDto 1건'
MakeS 3 '등록' 'SupplierFormPage.jsx' 'POST' '/api/suppliers' 'Body: supplier_name, contact_number, address, is_active; business_id는 세션 사용' 'SuppliersDto 등록 결과'
MakeS 4 '수정' 'SupplierFormPage.jsx' 'PUT' '/api/suppliers/{supplierId}' 'Path: supplierId; Body: supplier_name, contact_number, address; 소속 검증' 'SuppliersDto 수정 결과'
MakeS 5 '삭제 요청·비활성화' 'SupplierDetailPage.jsx' 'PATCH' '/api/suppliers/{supplierId}/deactivate' 'Path: supplierId; 서버가 is_active = N 처리' '비활성화 SuppliersDto 결과'
MakeS 6 '검색' 'SupplierListPage.jsx' 'GET' '/api/suppliers' 'Query: supplierName, contactNumber, isActive; business_id 소속 조건' '검색 SuppliersDto 목록'
