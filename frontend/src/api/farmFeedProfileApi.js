import {api} from './commonApi.js';
/*
 * 농가별 사료 보유량 CRUD API 호출 모듈이다.
 * 전달 파라미터:
 * - farmId: URL 경로에서 받은 농가 번호
 * - profileId 또는 id: 보유량 기록 번호
 * - record: 상품·보유량·보고 시각·출처 데이터
 * 수신 위치:
 * - toRow()가 백엔드 profileId, farmId, productId를 화면용 문자열 ID로 변환한다.
 */

const toRow = row => ({...row, id: String(row.profileId), farmId: String(row.farmId), productId: String(row.productId)});

export async function getFarmFeedProfiles(farmId) {
    return (await api(`/farms/${farmId}/feed-profiles`)).map(toRow);
}

export async function getFarmFeedProfile(farmId, id) {
    return toRow(await api(`/farms/${farmId}/feed-profiles/${id}`));
}

export async function createFarmFeedProfile(farmId, record) {
    return toRow(await api(`/farms/${farmId}/feed-profiles`, record, {method: 'POST'}));
}

export async function updateFarmFeedProfile(farmId, id, record) {
    return toRow(await api(`/farms/${farmId}/feed-profiles/${id}`, record, {method: 'PUT'}));
}

export const deleteFarmFeedProfile = (farmId, id) => api(`/farms/${farmId}/feed-profiles/${id}`, undefined, {method: 'DELETE'});
