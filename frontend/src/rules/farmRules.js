/*
 * 농가 입력 화면에서 사용하는 유효성 검사 규칙 모듈이다.
 * FarmFormPage가 입력값을 전송하기 전에 이 규칙을 호출한다.
 */
export const isLocked = () => false;
export const validateRecord = () => '';
export const deletionProblem = () => '';
export function validateFields(values, data, set) {
  if (values.deliveryLeadDays !== '' && Number(values.deliveryLeadDays) < 0) set('deliveryLeadDays', '납품 소요일은 0 이상이어야 합니다.');
}
