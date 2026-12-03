import {useRef,useState} from 'react';
import {api} from '../../api/commonApi.js';

export function useFieldChecks(values,errors,checks={}){
  const [touch,setTouch]=useState({}),[all,setAll]=useState(false),[remote,setRemote]=useState({}),[server,setServer]=useState({});
  const seq=useRef({});
  const touchField=k=>setTouch(t=>({...t,[k]:true}));
  function change(k){
    seq.current[k]=(seq.current[k]||0)+1;
    setRemote(r=>({...r,[k]:null}));setServer({});
  }
  async function blur(k){
    touchField(k);
    if(!checks[k] || errors[k] || !values[k])return;
    const seqNo=seq.current[k]=(seq.current[k]||0)+1;
    setRemote(r=>({...r,[k]:{busy:true}}));
    try{
      const [path,body]=checks[k];
      const result=await api(path,{...body,value:values[k]});
      if(seqNo===seq.current[k])setRemote(r=>({...r,[k]:{ok:result.available,error:result.available?'':'이미 사용 중인 값입니다.'}}));
    }catch{if(seqNo===seq.current[k])setRemote(r=>({...r,[k]:{note:'저장할 때 다시 확인합니다.'}}));}
  }
  const error=k=>server[k]||((all||touch[k])&&(errors[k]||remote[k]?.error))||'';
  function submit(form){
    setAll(true);const invalid=Object.keys(errors).length>0||Object.values(remote).some(x=>x?.error);
    if(invalid)requestAnimationFrame(()=>form?.querySelector('[aria-invalid="true"]')?.focus());
    return !invalid;
  }
  return {blur,change,touchField,submit,error,serverErrors:setServer,remote,touch,all};
}
