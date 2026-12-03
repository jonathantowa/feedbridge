import AddressField from '../../common/components/AddressField.jsx';
import {formatPhone,formatBusinessNumber} from '../../common/utils/inputRules.js';
import {useRef,useState} from 'react';
/*
 * 사업자·계정 등록, 수정, 상태 변경에 공통으로 사용하는 폼 컴포넌트이다.
 * 전달 파라미터: kind(businesses 또는 accounts), mode(new·update·status)
 * 수신 위치: useMaster()의 CRUD 함수와 useParams()의 id를 사용해 요청을 구성한다.
 */
import {Link,useNavigate,useParams,useSearchParams} from 'react-router';
import {Save} from "lucide-react";
import {useMaster} from '../MasterLayout.jsx';

import {businessFields,accountFields,activeStates,roleNames,directoryErrors} from '../../rules/accountRules.js';
import {api} from '../../api/commonApi.js';
import {useSession} from '../../auth/session.jsx';
import {useFieldChecks} from '../../common/hooks/useFieldChecks.js';

import PageHeader from '../../common/components/PageHeader.jsx';
import Icon from '../../common/components/Icon.jsx';


import {labelFor,root,head,Missing} from "./DirectoryUi.jsx";
export default function DirectoryForm({kind,mode}){
  const {id}=useParams(),ctx=useMaster(),record=ctx[kind].find(row=>row.id===id);
  if(mode!=='new'&&!record)return <Missing kind={kind}/>;
  return <EditForm key={[kind,id,mode].join('-')} kind={kind} mode={mode} original={record}/>;
}
function EditForm({kind,mode,original}){
  const ctx=useMaster(),{user}=useSession(),navigate=useNavigate(),[query]=useSearchParams(),form=useRef(null);
  const business=kind==='businesses',creating=mode==='new',statusOnly=mode==='status',label=labelFor(kind),base=root(kind);
  const [values,setValues]=useState(()=>original?{...original}:{
    businessNumber:'',businessName:'',contactNumber:'',address:'',isActive:'Y',
    loginId:'',role:'BUSINESS',businessId:query.get('businessId')||'',password:'',confirm:'',
  });
  const [saving,setSaving]=useState(false),[error,setError]=useState('');
  const errors=statusOnly?{}:directoryErrors(kind,values,ctx,creating),unique=business?'businessNumber':'loginId';
  const check=useFieldChecks(values,errors);
  const change=(key,value)=>{check.change(key);if(key==='contactNumber'&&/[^0-9-]/.test(value)||key==='loginId'&&/[^A-Za-z0-9]/.test(value))check.touchField(key);setError('');setValues(previous=>({...previous,[key]:business&&key==='businessNumber'?formatBusinessNumber(value):key==='contactNumber'?formatPhone(value):value,...(key==='role'&&value==='MASTER'?{businessId:''}:{})}));};
  const allFields=business?businessFields:accountFields;
  const fields=allFields.filter(([key])=>(!statusOnly||key==='isActive')&&(!creating||key!=='isActive')&&(creating||!['password','confirm'].includes(key))&&(key!=='businessId'||values.role==='BUSINESS'));
  const options={isActive:Object.entries(activeStates),role:Object.entries(roleNames),businessId:ctx.businesses.filter(row=>row.isActive==='Y').map(row=>[row.id,row.businessName])};
  const selfAccount=!business&&String(original?.id)===String(user.id);
  const inactiveUpdate=!creating&&!statusOnly&&original?.isActive!=='Y';
  async function submit(event){
    event.preventDefault();
    if(saving||!check.submit(form.current)||selfAccount&&statusOnly&&values.isActive!=='Y')return;
    setSaving(true);
    const payload=business?{
      businessNumber:values.businessNumber.replace(/\D/g,''),businessName:values.businessName.trim(),contactNumber:values.contactNumber.trim()||null,address:values.address.trim()||null,isActive:values.isActive,
    }:{
      loginId:values.loginId.trim(),role:values.role,businessId:values.role==='BUSINESS'?Number(values.businessId):null,isActive:values.isActive,
      ...(creating?{passwordHash:values.password}:{}),
    };
    try{
      const endpoint=business?'/businesses':'/accounts';
      const deactivating=statusOnly&&values.isActive==='N';
      const url=deactivating?`${endpoint}/${original.id}/deactivate`:creating?endpoint:`${endpoint}/${original.id}`;
      const response=await api(url,deactivating?undefined:payload,{method:deactivating?'PATCH':creating?'POST':'PUT'});
      await ctx.refresh({throwOnError:true});
      const savedId=business?response?.businessId:response?.accountId;
      navigate(base+'/'+(savedId??original?.id),{replace:true});
    }catch(err){check.serverErrors(err.fields||{});setError(err.message);}finally{setSaving(false);}
  }
  return <>{head(kind,original?'/'+original.id:'')}<PageHeader eyebrow="PLATFORM DIRECTORY" title={`${label} ${statusOnly?'상태 변경':creating?'등록':'정보 수정'}`} description={business?values.businessName:values.loginId}/>
    {inactiveUpdate?<section className="panel p-4"><div className="inline-alert warning"><Icon name="ShieldCheck"/>비활성 기록의 정보는 수정할 수 없습니다. 먼저 활성 상태로 전환해 주세요.</div><Link className="btn btn-outline-primary mt-3" to={base+'/'+original.id+'/status'}>활성 상태로 전환</Link></section>:<section className="panel profile-panel"><form className="entity-form" noValidate ref={form} onSubmit={submit}><div className="row g-4">{fields.map(([key,fieldLabel,max])=>{
      const invalid=check.error(key),isSelect=Boolean(options[key]),selfStatus=selfAccount&&key==='isActive';
      const props={id:'dir-'+key,name:key,value:values[key]??'',disabled:saving||selfStatus||(key==='role'&&!creating),onBlur:()=>check.blur(key),'aria-invalid':!!invalid,'aria-describedby':invalid?'dir-error-'+key:undefined,onChange:event=>{change(key,event.target.value);if(isSelect)check.touchField(key);}};
      return <div key={key} className={statusOnly||key==='address'?'col-12':'col-md-6'}><label className="form-label" htmlFor={props.id}>{fieldLabel}{!['contactNumber','address'].includes(key)&&<span className="required-star"> *</span>}</label>
        {business&&key==='address'?<AddressField id={props.id} value={values.address||''} invalid={invalid} disabled={saving} onBlur={()=>check.blur(key)} onChange={value=>change(key,value)}/>:isSelect?<select {...props} className="form-select">{key==='businessId'&&<option value="">사업자 선택</option>}{options[key].map(([value,text])=><option key={value} value={value}>{text}</option>)}</select>:
        <input {...props} className="form-control" type={['password','confirm'].includes(key)?'password':key==='contactNumber'?'tel':'text'} maxLength={key==='loginId'?20:key==='businessNumber'?12:business&&key==='businessName'?undefined:max} autoComplete={['password','confirm'].includes(key)?'new-password':'off'} placeholder={key==='loginId'?'영문·숫자 4~20자 (예: biz001)':key==='businessNumber'?'예: 123-45-67890':key==='contactNumber'?'예: 010-1234-5678':key==='businessName'?'예: 피드브릿지 대구유통':undefined}/>}
        {invalid&&!(business&&key==='address')?<p id={'dir-error-'+key} className="field-error">{invalid}</p>:check.remote[key]?.busy?<p className="focus-note" role="status">중복 확인 중…</p>:check.remote[key]?.ok?<p className="field-ok">✓ 사용할 수 있습니다.</p>:key==='password'?<p className="form-text">영문·숫자·특수문자를 포함해 8~30자</p>:null}</div>;
    })}</div>{statusOnly&&<p className="inline-alert mt-4">{values.isActive==='N'?(business?'사업자를 비활성화하면 해당 사업자 소속 계정의 로그인이 차단됩니다. 기록은 삭제하지 않습니다.':'계정을 비활성화하면 해당 계정의 로그인이 차단됩니다. 계정 기록은 삭제하지 않습니다.'):business?'사업자를 활성화합니다. 소속 계정의 활성 상태는 별도로 유지됩니다.':'계정을 활성화합니다.'}</p>}
    {error&&<p className="fb-form-error" role="alert">{error}</p>}<div className="form-actions"><Link className="btn btn-light" to={original?base+'/'+original.id:base}>취소</Link><button className="btn btn-primary" disabled={saving||selfAccount&&statusOnly}><Save size={16}/>{saving?'저장 중…':'저장'}</button></div></form></section>}
  </>;
}

