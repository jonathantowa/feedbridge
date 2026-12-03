import DeleteConfirmCard from '../../common/components/DeleteConfirmCard.jsx';
import {useState} from 'react';
/*
 * 사업자·계정 실제 삭제 전 확인 절차를 제공하는 공통 화면이다.
 * 전달 파라미터: kind로 삭제 대상 도메인을 구분하고, URL id로 대상을 찾는다.
 */
import {Link,useNavigate,useParams} from 'react-router';
import {Trash2} from 'lucide-react';
import {api} from '../../api/commonApi.js';
import {useMaster} from '../MasterLayout.jsx';
import {useSession} from '../../auth/session.jsx';
import PageHeader from '../../common/components/PageHeader.jsx';
import {head,labelFor,root,Missing} from './DirectoryUi.jsx';

export default function DirectoryDeletePage({kind}) {
  const {id}=useParams(),ctx=useMaster(),{user}=useSession(),navigate=useNavigate();
  const [checked,setChecked]=useState(false),[busy,setBusy]=useState(false),[error,setError]=useState('');
  const record=ctx[kind].find(row=>row.id===id);
  if(!record)return <Missing kind={kind}/>;
  const business=kind==='businesses',label=labelFor(kind),name=business?record.businessName:record.loginId;
  const self=!business&&String(user.id)===id;
  const base=root(kind);
  async function submit(){
    if(!checked||busy||self)return;
    setBusy(true);setError('');
    try{
      await api(`/${kind}/${id}`,undefined,{method:'DELETE'});
      await ctx.refresh({throwOnError:true});
      navigate(base,{replace:true});
    }catch(err){setError(err.message);}finally{setBusy(false);}
  }
  return <>{head(kind,'/'+id)}<PageHeader eyebrow="DELETE" title={`${label} 삭제`} description="삭제할 대상을 확인해 주세요."/>
    <DeleteConfirmCard title={self?'현재 로그인 계정은 삭제할 수 없습니다.':`${label}을 삭제하시겠습니까?`} targetName={name} blocked={self} warning={business?'소속 계정이나 업무 데이터가 있으면 삭제할 수 없습니다. 삭제 후 복구할 수 없습니다.':'삭제한 계정은 다시 로그인할 수 없습니다.'} onCancel={()=>navigate(`${base}/${id}`)} onConfirm={async()=>{await api(`/${kind}/${id}`,undefined,{method:'DELETE'});await ctx.refresh({throwOnError:true});navigate(base,{replace:true})}}/>
  </>;
}
