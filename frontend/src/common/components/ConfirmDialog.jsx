import {useEffect,useRef} from 'react';
import Icon from './Icon.jsx';
export default function ConfirmDialog({open,title,children,onClose,onConfirm,confirmLabel='확정',danger=false}){
  const ref=useRef(null);
  useEffect(()=>{const dialog=ref.current;if(open&&!dialog.open)dialog.showModal();if(!open&&dialog.open)dialog.close();},[open]);
  return <dialog className="confirm-dialog" ref={ref} onCancel={e=>{e.preventDefault();onClose();}} onClick={e=>{if(e.target===ref.current)onClose();}}><div className="dialog-header"><span className={`dialog-symbol ${danger?'danger':''}`}><Icon name={danger?'AlertTriangle':'CheckCircle2'} size={25}/></span><button className="icon-button" onClick={onClose} aria-label="확인 창 닫기"><Icon name="X"/></button></div><h2>{title}</h2><div className="dialog-body">{children}</div><div className="dialog-actions"><button type="button" className="btn btn-light" onClick={onClose}>취소</button><button type="button" className={`btn ${danger?'btn-danger':'btn-primary'}`} onClick={onConfirm}>{confirmLabel}</button></div></dialog>;
}
