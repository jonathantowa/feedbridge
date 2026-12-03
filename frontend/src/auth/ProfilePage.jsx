import {useState} from 'react';
import {KeyRound} from 'lucide-react';
import {api} from '../api/commonApi.js';
import {useSession} from './session.jsx';
const passwordRule=value=>/^(?=.*[A-Za-z])(?=.*\d)(?=.*[^A-Za-z0-9\s])\S{8,30}$/.test(value);
import PageHeader from '../common/components/PageHeader.jsx';
/*
 * 현재 로그인 사용자의 정보와 비밀번호 변경 화면이다.
 * 입력: useSession()의 user, 폼 current/password/confirm | 전송: POST/PUT 공통 API의 /password 요청
 * 주석 적용 위치: user 수신 10행, submit() 13행, api('/password', v) 13행 기준
 */

export default function ProfilePage(){
  const {user}=useSession(),business=user.type==='BUSINESS';
  const [v,set]=useState({current:'',password:'',confirm:''}),[touched,touch]=useState({}),[busy,setBusy]=useState(false),[notice,setNotice]=useState(''),[server,setServer]=useState({});
  const errors={...(!v.current?{current:'현재 비밀번호를 입력해 주세요.'}:{}),...(!passwordRule(v.password)?{password:'영문·숫자·특수문자를 포함해 8~30자로 입력해 주세요.'}:{}),...(v.confirm!==v.password||!v.confirm?{confirm:'새 비밀번호와 일치해야 합니다.'}:{})};
  // 프론트 규칙을 통과한 비밀번호 입력값을 현재 사용자 비밀번호 변경 API로 전달한다.
  async function submit(e){e.preventDefault();touch({current:true,password:true,confirm:true});if(busy||Object.keys(errors).length)return;setBusy(true);setNotice('');try{await api('/password',v);set({current:'',password:'',confirm:''});touch({});setNotice('비밀번호를 변경했습니다.');}catch(e){setServer(e.fields||{});setNotice(e.message);}finally{setBusy(false);}}
  return <><PageHeader eyebrow="ACCOUNT" title="내 계정" description={user.businessName||'플랫폼 마스터'}/><section className="panel profile-panel registry-detail"><dl>{[['사용자',user.name],['로그인 아이디',user.loginId],['계정 유형',business?'사업자':'마스터'],['최근 로그인',user.lastLoginAt||'—']].map(([k,x])=><div key={k}><dt>{k}</dt><dd>{x}</dd></div>)}</dl></section>
  <section className="panel security-panel"><div className="panel-heading"><h2>비밀번호 변경</h2><KeyRound size={20}/></div><form noValidate onSubmit={submit} className="entity-form"><div className="row g-3">{[['current','현재 비밀번호'],['password','새 비밀번호'],['confirm','새 비밀번호 확인']].map(([k,l])=>{
    const msg=server[k]||(touched[k]?errors[k]:'');
    return <div className="col-12" key={k}><label className="form-label" htmlFor={'profile-'+k}>{l}</label><input className="form-control" id={'profile-'+k} type="password" value={v[k]} maxLength={k==='current'?128:30} autoComplete={k==='current'?'current-password':'new-password'} onChange={e=>{set({...v,[k]:e.target.value});setServer({});setNotice('');}} onBlur={()=>touch(t=>({...t,[k]:true}))} aria-invalid={!!msg} aria-describedby={msg?'msg-'+k:undefined}/>{msg&&<p className="field-error" id={'msg-'+k}>{msg}</p>}</div>;
  })}</div><button className="btn btn-primary mt-4" disabled={busy}>변경 사항 저장</button></form></section>{notice&&<p className="inline-alert mt-3" role="status">{notice}</p>}</>;
}
