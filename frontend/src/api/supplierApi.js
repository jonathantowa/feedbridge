import {api} from './commonApi.js';
/*
 * 공급업체 CRUD REST API 호출 모듈이다.
 * 전달 파라미터:
 * - id: 공급업체 식별자
 * - record: 공급업체명·연락처·주소·활성 상태
 * 수신 위치:
 * - toSupplier()가 supplierId, supplierName, contactNumber를 화면용 형식으로 변환한다.
 */

const toSupplier = row => ({...row, id: String(row.supplierId), name: row.supplierName, phone: row.contactNumber});

export async function getSuppliers() {
  return (await api('/suppliers')).map(toSupplier);
}

export async function getSupplier(id) {
  return toSupplier(await api(`/suppliers/${id}`));
}

export async function createSupplier(record) {
  return toSupplier(await api('/suppliers', {
    supplierName: record.name,
    contactNumber: record.phone || null,
    address: record.address || null,
    isActive: record.isActive
  }, {method: 'POST'}));
}

export async function updateSupplier(id, record) {
  return toSupplier(await api(`/suppliers/${id}`, {
    supplierName: record.name,
    contactNumber: record.phone || null,
    address: record.address || null,
    isActive: record.isActive
  }, {method: 'PUT'}));
}

export const deleteSupplier = id => api(`/suppliers/${id}`, undefined, {method: 'DELETE'});
