/*
 * 상태 문자열을 화면 배지 색상으로 변환하는 공통 표현 규칙이다.
 */
export const tones={정상:'green','판매 중':'green','사용 가능':'green',확정:'green',해결:'green','입고 완료':'green','출고 완료':'green',사용:'green',완료:'green',성공:'green','실행 중':'blue',관심:'amber','재고 부족':'amber','부족 위험':'amber','공급 지연':'amber','진행 중':'amber',주의:'amber','검수 대기':'amber','출고 대기':'blue','발주 완료':'blue',접수:'blue',긴급:'red','출고 제한':'red','출고 불가':'red','사용 중지':'red','거래 중지':'red','실패':'red',취소:'gray','판매 중지':'gray','작성 중':'gray',미사용:'gray'};
export const statusTone=value=>value==='정상'?'blue':value==='부족 위험'?'red':tones[value];
