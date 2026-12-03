// 표시 형식과 서버 전송값을 분리한다. 사업자번호는 저장 시 숫자만 전송한다.
export const digits=v=>String(v||'').replace(/\D/g,'');
export function formatPhone(v){if(/[^0-9-]/.test(v))return v;const n=digits(v).slice(0,11),head=n.startsWith('02')?2:3;if(n.length<=head)return n;if(n.length<=head+4)return n.slice(0,head)+'-'+n.slice(head);return n.slice(0,head)+'-'+n.slice(head,-4)+'-'+n.slice(-4)}
export function formatBusinessNumber(v){const n=digits(v).slice(0,10);return n.length<=3?n:n.length<=5?n.slice(0,3)+'-'+n.slice(3):n.slice(0,3)+'-'+n.slice(3,5)+'-'+n.slice(5)}
export const phoneError=v=>/[^0-9-]/.test(v)?'연락처는 숫자만 입력해 주세요. 한글·영문·공백은 사용할 수 없습니다.':!v||/^(02|0[3-6][1-5]|070|010|011|016|017|018|019)-\d{3,4}-\d{4}$/.test(v)?'':'전화번호 형식을 확인해 주세요. 예: 010-1234-5678';
export const nameError=v=>!v.trim()?'이름을 입력해 주세요.':v.trim().length>20?'20자 이내로 입력해 주세요.':!/^[가-힣0-9 -]+$/.test(v.trim())?'한글·숫자·공백·하이픈만 입력해 주세요.':'';
export const addressError=v=>v.length>255?'기본주소와 상세주소는 합쳐서 255자 이내로 입력해 주세요.':'';
