/* API 응답 누락값을 화면 기본값으로 보정한다. 요청 파라미터를 전송하지 않는 표시용 함수이다. */
export const projectRows=rows=>rows.map(f=>({...f,deliveryLeadDays:f.deliveryLeadDays??2,isActive:f.isActive||'Y'}));
