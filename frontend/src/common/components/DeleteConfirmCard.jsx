import {useRef,useState} from 'react';
import './DeleteConfirmCard.css';
/* 확인 체크는 UI 상태만 변경한다. 확정 버튼에서만 요청을 실행하고 실패하면 화면을 유지한다. */
export default function DeleteConfirmCard({title='삭제하시겠습니까?',targetName,details,warning='삭제 후 복구할 수 없습니다.',onConfirm,onCancel,cancelTo,action='삭제 확정',blocked=false}){
 const [confirmed,setConfirmed]=useState(false),[busy,setBusy]=useState(false),[error,setError]=useState(''),lock=useRef(false);
 async function submit(){if(!confirmed||blocked||lock.current)return;lock.current=true;setBusy(true);setError('');try{await onConfirm()}catch(e){setError(e.message||'요청을 처리하지 못했습니다.')}finally{lock.current=false;setBusy(false)}}
 return <section className={`panel confirmation-card ${confirmed?'confirmed':''}`}><h2>{title}</h2><div className="confirmation-target">{targetName}</div>{details&&<p className="confirmation-details">{details}</p>}<p>{warning}</p>{!blocked&&<label className="confirmation-check"><input type="checkbox" checked={confirmed} disabled={busy} onChange={e=>setConfirmed(e.target.checked)}/><span>{confirmed?'대상 확인 완료':'처리할 대상을 확인했습니다.'}</span></label>}{error&&<p className="inline-alert danger" role="alert">{error}</p>}<div className="confirmation-actions"><button type="button" className="btn btn-light" disabled={busy} onClick={()=>onCancel?onCancel():window.location.assign(cancelTo)}>취소</button><button type="button" className="btn btn-danger" disabled={!confirmed||busy||blocked} onClick={submit}>{busy?'처리 중…':action}</button></div></section>
}
