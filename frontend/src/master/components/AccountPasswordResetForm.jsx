import {useState} from "react";
/*
 * 마스터가 특정 계정의 비밀번호를 재설정하는 화면이다.
 * 수신 위치: useParams()의 id로 대상 계정을 식별하고 계정 API에 새 비밀번호를 전송한다.
 */
import {useParams} from "react-router";

import {useMaster} from '../MasterLayout.jsx';


import {api} from '../../api/commonApi.js';



import PageHeader from '../../common/components/PageHeader.jsx';



import {head,Missing} from "./DirectoryUi.jsx";
export default function AccountPasswordResetForm(){
  const {id}=useParams(),ctx=useMaster(),record=ctx.accounts.find(account=>account.id===id),[password,setPassword]=useState(''),[error,setError]=useState(''),[busy,setBusy]=useState(false);
  if(!record)return <Missing kind="accounts"/>;
  async function issue(){if(busy)return;setBusy(true);try{setPassword((await api('/master/reset-password',{id})).password);}catch(err){setError(err.message);}finally{setBusy(false);}}
  return <>{head('accounts','/'+id)}<PageHeader title="임시 비밀번호 발급" description={record.loginId}/><div className="panel registry-detail profile-panel">{password?<><p>발급한 비밀번호를 사용자에게 전달하세요. 화면을 떠나면 다시 표시되지 않습니다.</p><output className="issued-secret">{password}</output></>:<><p>발급하면 기존 비밀번호와 로그인 세션이 만료됩니다.</p><button className="btn btn-primary mt-3" onClick={issue} disabled={busy}>임시 비밀번호 발급</button></>}{error&&<p className="field-error" role="alert">{error}</p>}</div></>;
}
