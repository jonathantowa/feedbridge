/* API 응답의 주소·활성 상태 누락값을 화면 기본값으로 보정하는 표시용 함수이다. */
export const projectRows=rows=>rows.map(s=>({...s,address:s.address||s.region||'',isActive:s.isActive||'Y'}));
