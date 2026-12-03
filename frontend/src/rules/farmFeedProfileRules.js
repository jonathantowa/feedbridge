/*
 * 사료 보유량 등록·수정 화면의 상품·잔량·보고 시각 유효성 검사 규칙이다.
 */
export function validateFarmFeedProfile(values){
  if(!values.productId)return '상품을 입력해 주세요.';
  if(values.reportedStockKg===''||Number(values.reportedStockKg)<0)return '보고 잔량은 0 이상이어야 합니다.';
  return '';
}
