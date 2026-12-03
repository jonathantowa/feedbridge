/*
 * 일일 소비량 등록·수정 화면의 상품·사용일·소비량 유효성 검사 규칙이다.
 */
export function validateFarmDailyConsumption(values){
  if(!values.productId)return '상품을 입력해 주세요.';
  if(!values.usageDate)return '사용일을 입력해 주세요.';
  const now=new Date(),today=`${now.getFullYear()}-${String(now.getMonth()+1).padStart(2,'0')}-${String(now.getDate()).padStart(2,'0')}`;
  if(values.usageDate>today)return '미래 날짜의 실제 소비량은 등록할 수 없습니다.';
  if(values.consumedKg===''||Number(values.consumedKg)<0)return '소비량은 0 이상이어야 합니다.';
  return '';
}
