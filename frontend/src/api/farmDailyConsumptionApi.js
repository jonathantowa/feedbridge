import {api} from './commonApi.js';
/*
 * 농가별 일일 소비량 CRUD API 호출 모듈이다.
 * 전달 파라미터:
 * - farmId: URL 경로에서 받은 농가 번호
 * - consumptionId 또는 id: 소비 기록 번호
 * - record: 상품·사용일·소비량·출처 데이터
 * 수신 위치:
 * - toRow()가 백엔드 consumptionId, farmId, productId를 화면용 문자열 ID로 변환한다.
 */

const toRow = row => ({...row, id: String(row.consumptionId), farmId: String(row.farmId), productId: String(row.productId)});

export async function getFarmDailyConsumptions(farmId) {
    return (await api(`/farms/${farmId}/consumptions`)).map(toRow);
}

export async function getFarmDailyConsumption(farmId, id) {
    return toRow(await api(`/farms/${farmId}/consumptions/${id}`));
}

export async function createFarmDailyConsumption(farmId, record) {
    return toRow(await api(`/farms/${farmId}/consumptions`, record, {method: 'POST'}));
}

export async function updateFarmDailyConsumption(farmId, id, record) {
    return toRow(await api(`/farms/${farmId}/consumptions/${id}`, record, {method: 'PUT'}));
}

export const deleteFarmDailyConsumption = (farmId, id) => api(`/farms/${farmId}/consumptions/${id}`, undefined, {method: 'DELETE'});
