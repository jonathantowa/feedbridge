/* 상품 화면의 클라이언트 검증 보조 함수다. 현재 상품 변경 API가 없어 잠금·삭제 제약은 적용하지 않는다. */
export const isLocked = () => false;
export function validateRecord(data, record) { return data?.products?.some(row => row.id !== record.id && String(row.code).toLowerCase() === String(record.code || '').toLowerCase()) ? '이미 사용 중인 상품 코드입니다.' : ''; }
export const deletionProblem = () => '';
export const validateFields = () => {};
