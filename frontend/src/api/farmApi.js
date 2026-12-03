import {api} from './commonApi.js';
/*
 * 농가 CRUD REST API 호출 모듈이다.
 * 전달 파라미터:
 * - id 또는 farmId: URL 경로의 농가 식별자
 * - record: 농가 등록·수정 폼에서 전달한 농가 데이터
 * 수신 위치:
 * - 각 API 응답은 toFarm()에서 화면용 id, name, phone 형식으로 변환한다.
 */

const toFarm = row => ({...row, id: String(row.farmId), name: row.farmName, phone: row.contactNumber});

export async function getFarms() {
  return (await api('/farms')).map(toFarm);
}

export async function getFarm(id) {
  return toFarm(await api(`/farms/${id}`));
}

export async function createFarm(record) {
  return toFarm(await api('/farms', {
    farmName: record.name,
    contactNumber: record.phone || null,
    address: record.address || null,
    deliveryLeadDays: Number(record.deliveryLeadDays || 0),
    isActive: record.isActive
  }, {method: 'POST'}));
}

export async function updateFarm(id, record) {
  return toFarm(await api(`/farms/${id}`, {
    farmName: record.name,
    contactNumber: record.phone || null,
    address: record.address || null,
    deliveryLeadDays: Number(record.deliveryLeadDays || 0),
    isActive: record.isActive
  }, {method: 'PUT'}));
}

export const deleteFarm = id => api(`/farms/${id}`, undefined, {method: 'DELETE'});
