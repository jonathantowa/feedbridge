export const isLocked = () => false;
/*
 * 공급업체별 상품 등록·수정 화면에서 사용하는 입력 유효성 검사 규칙이다.
 */
export const validateRecord = () => '';
export function deletionProblem(data, record) { return record?.isActive === 'N' ? '비활성 공급상품은 삭제할 수 없습니다.' : ''; }
export function validateFields(values, data, set) {
  if (data?.supplierProducts?.some(row => row.id !== values.id && row.supplierId === values.supplierId && row.productId === values.productId)) set('productId', '해당 공급업체와 상품의 연결이 이미 있습니다.');
}
