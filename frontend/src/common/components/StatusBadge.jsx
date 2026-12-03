let resolveTone=()=>undefined;
export function configureStatusTone(resolve){resolveTone=resolve;}
export default function StatusBadge({value,tone}){const label=({Y:'활성',N:'비활성',AVAILABLE:'공급 가능',BLOCKED:'공급 중단',REPORTED:'직접 입력',SIMULATED:'시연 데이터'})[value]||value;const stateTone=['Y','활성','AVAILABLE'].includes(value)?'green':['N','비활성','BLOCKED'].includes(value)?'red':undefined;return <span className={`status-badge ${tone||stateTone||resolveTone(value)||'gray'}`}><span className="status-dot"/>{label||'?'}</span>;}
