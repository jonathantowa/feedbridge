import {getFarms} from './farmApi.js';
/*
 * 사업자 대시보드와 농가별 요약 화면이 사용할 전체 농가 보유량·소비량 데이터를 조합한다.
 * 수신 위치: 농가 목록을 기준으로 농가별 보유량·소비량 API를 호출해 집계 화면에 전달한다.
 */
import {getFarmFeedProfiles} from './farmFeedProfileApi.js';
import {getFarmDailyConsumptions} from './farmDailyConsumptionApi.js';

export async function getFarmOverviewData() {
    // 활성 농가만 대상으로 각 농가 API를 병렬 호출한 뒤 1차원 목록으로 합친다.
    const farms = (await getFarms()).filter(farm => farm.isActive !== 'N');
    const [profiles, consumptions] = await Promise.all([Promise.all(farms.map(farm => getFarmFeedProfiles(farm.id))).then(rows => rows.flat()), Promise.all(farms.map(farm => getFarmDailyConsumptions(farm.id))).then(rows => rows.flat())]);
    return {farms, profiles, consumptions};
}
