/*
 * 계정·사업자 화면에서 공통으로 사용하는 상태명·역할명·폼 필드 정의이다.
 * 전달 위치:
 * - DirectoryForm, AccountListPage, AccountDetailPage 등이 import하여 사용한다.
 */
export const activeStates = {Y:'활성', N:'비활성'};
export const roleNames = {BUSINESS:'사업자', MASTER:'마스터'};
export const businessFields = [['businessNumber','사업자등록번호',10],['businessName','사업자명',100],['contactNumber','연락처',30],['address','주소',255],['isActive','사용 상태']];
export const accountFields = [['loginId','로그인 ID',100],['role','계정 역할'],['businessId','소속 사업자'],['isActive','사용 상태'],['password','비밀번호',30],['confirm','비밀번호 확인',30]];
export function directoryErrors(kind,values,context,creating){
  if(kind!=='businesses'){
    const errors={},id=String(values.loginId||'');
    if(!/^[A-Za-z0-9]{4,20}$/.test(id))errors.loginId='로그인 ID는 영문과 숫자 4~20자로 입력해 주세요.';
    if(creating){
      if(!/^(?=.*[A-Za-z])(?=.*\d)(?=.*[^A-Za-z0-9\s])\S{8,30}$/.test(values.password||''))errors.password='영문·숫자·특수문자를 포함해 8~30자로 입력해 주세요.';
      if(!values.confirm||values.password!==values.confirm)errors.confirm='비밀번호가 일치하지 않습니다.';
    }
    if(values.role==='BUSINESS'&&!values.businessId)errors.businessId='소속 사업자를 선택해 주세요.';
    return errors;
  }
  const errors={},number=String(values.businessNumber||'').replace(/\D/g,'');
  if(number.length!==10)errors.businessNumber='사업자등록번호는 숫자 10자리로 입력해 주세요.';
  const name=String(values.businessName||'').trim();
  if(!name)errors.businessName='사업자명을 입력해 주세요.';
  else if(name.length>20)errors.businessName='사업자명은 20자 이내로 입력해 주세요.';
  else if(!/^[가-힣0-9 -]+$/.test(name))errors.businessName='한글·숫자·공백·하이픈만 입력해 주세요.';
  if(/[^0-9-]/.test(values.contactNumber||''))errors.contactNumber='연락처는 숫자만 입력해 주세요. 한글·영문·공백은 사용할 수 없습니다.';
  else if(values.contactNumber&&!/^(02|0[3-6][1-5]|070|010|011|016|017|018|019)-\d{3,4}-\d{4}$/.test(values.contactNumber))errors.contactNumber='전화번호 형식을 확인해 주세요. 예: 010-1234-5678';
  if((values.address||'').length>255)errors.address='기본주소와 상세주소는 합쳐서 255자 이내로 입력해 주세요.';
  if(context.businesses.some(row=>String(row.id)!==String(values.id)&&String(row.businessNumber||'').replace(/\D/g,'')===number))errors.businessNumber='이미 등록된 사업자등록번호입니다.';
  return errors;
}
