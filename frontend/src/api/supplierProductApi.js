import {api} from './commonApi.js';
/*
 * 공급업체별 상품 연결의 조회·등록·수정·비활성화 API 호출 모듈이다.
 * 전달 파라미터:
 * - id: 공급업체별 상품 연결 식별자
 * - record: supplierId, productId, leadTimeDays, isActive
 * 수신 위치:
 * - toSupplierProduct()가 백엔드 응답 ID를 화면에서 비교하기 쉬운 문자열로 변환한다.
 */

const toSupplierProduct = row => ({
  ...row,
  id: String(row.supplierProductId),
  supplierId: String(row.supplierId),
  productId: String(row.productId)
});

export async function getSupplierProducts() {
  return (await api('/supplier-products?isActive=Y')).map(toSupplierProduct);
}

export async function getSupplierProduct(id) {
  return toSupplierProduct(await api(`/supplier-products/${id}`));
}

export async function createSupplierProduct(record) {
  return toSupplierProduct(await api('/supplier-products', {
    supplierId: Number(record.supplierId),
    productId: Number(record.productId),
    leadTimeDays: Number(record.leadTimeDays || 0),
    isActive: record.isActive
  }, {method: 'POST'}));
}

export async function updateSupplierProduct(id, record) {
  return toSupplierProduct(await api(`/supplier-products/${id}`, {
    supplierId: Number(record.supplierId),
    productId: Number(record.productId),
    leadTimeDays: Number(record.leadTimeDays || 0),
    isActive: record.isActive
  }, {method: 'PUT'}));
}

export const deactivateSupplierProduct = id => api(`/supplier-products/${id}/deactivate`, undefined, {method: 'PATCH'});
