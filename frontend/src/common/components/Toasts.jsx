import {useEffect} from 'react';
import Icon from './Icon.jsx';
function Toast({toast,dismiss}){useEffect(()=>{const id=setTimeout(()=>dismiss(toast.id),5500);return()=>clearTimeout(id);},[toast.id,dismiss]);return <div className={`app-toast ${toast.tone}`}><Icon name={toast.tone==='error'?'AlertTriangle':'CheckCircle2'} size={20}/><span>{toast.message}</span><button onClick={()=>dismiss(toast.id)} className="icon-button small" aria-label="알림 닫기"><Icon name="X" size={15}/></button></div>;}
export default function Toasts(){return null;}
