import AddressField from '../common/components/AddressField.jsx';
import {useRef} from 'react';
import {useFieldChecks} from '../common/hooks/useFieldChecks.js';
import {nameError,phoneError,addressError,formatPhone} from '../common/utils/inputRules.js';
import {useEffect, useState} from 'react';
/*
 * 농가 등록·수정 화면이다.
 * 수신 위치: useParams()로 farmId를 받고, 폼 제출 시 farmApi의 생성·수정 함수를 호출한다.
 */
import {Link, useNavigate, useParams} from 'react-router';
import PageHeader from '../common/components/PageHeader.jsx';
import {createFarm, getFarm, updateFarm} from '../api/farmApi.js';

export default function FarmFormPage({mode='create'}) {
  const {farmId} = useParams(), navigate = useNavigate(), editing = mode === 'update';
  const [values, setValues] = useState({farmName:'', contactNumber:'', address:'', deliveryLeadDays:'0', isActive:'Y'});
  const [error, setError] = useState(''), [saving, setSaving] = useState(false);
  useEffect(() => { if (editing) getFarm(farmId).then(row => setValues({farmName:row.name || '', contactNumber:row.phone || '', address:row.address || '', deliveryLeadDays:String(row.deliveryLeadDays || 0), isActive:row.isActive || 'Y'})).catch(e => setError(e.message)); }, [editing, farmId]);
  const formRef=useRef(null);
  const errors={};const n=nameError(values.farmName),p=phoneError(values.contactNumber),a=addressError(values.address);
  if(n)errors.farmName=n;if(p)errors.contactNumber=p;if(a)errors.address=a;
  if(!Number.isInteger(Number(values.deliveryLeadDays))||Number(values.deliveryLeadDays)<0||Number(values.deliveryLeadDays)>7)errors.deliveryLeadDays='0~7일 중 선택해 주세요.';
  if(!['Y','N'].includes(values.isActive))errors.isActive='운영 상태를 선택해 주세요.';
  const check=useFieldChecks(values,errors);
  function change(event) {const {name,value}=event.target;check.change(name);if(name==='contactNumber'&&/[^0-9-]/.test(value))check.touchField(name);setValues(previous => ({...previous,[name]:name==='contactNumber'?formatPhone(value):value}));}
  const message=key=>check.error(key)?<p id={key+'-error'} className="field-error" role="alert">{check.error(key)}</p>:null;
  const field=key=>({onBlur:()=>check.blur(key),'aria-invalid':!!check.error(key),'aria-describedby':check.error(key)?key+'-error':undefined});
  async function submit(event) {
    event.preventDefault();
    if(saving||!check.submit(formRef.current))return;
    setSaving(true); setError('');
    try { const row = editing ? await updateFarm(farmId, {...values, name:values.farmName, phone:values.contactNumber}) : await createFarm({...values, name:values.farmName, phone:values.contactNumber}); navigate(`/farms/${row.id}`, {replace:true}); }
    catch (e) { setError(e.message); } finally { setSaving(false); }
  }
  return <><PageHeader eyebrow={`FARMS / ${editing ? 'UPDATE' : 'CREATE'}`} title={`농가 ${editing ? '수정' : '등록'}`} back={editing ? `/farms/${farmId}` : '/farms'}/><section className="panel form-panel"><form className="entity-form validated-business-form" ref={formRef} onSubmit={submit} noValidate>
    <label className="form-label" htmlFor="farmName">농가명</label><div><input className="form-control" id="farmName" name="farmName" value={values.farmName} onChange={change} placeholder="예: 행복농장" {...field('farmName')}/>{message('farmName')}</div>
    <label className="form-label" htmlFor="contactNumber">연락처</label><div><input className="form-control" id="contactNumber" name="contactNumber" value={values.contactNumber} onChange={change} type="tel" inputMode="tel" placeholder="예: 010-1234-5678" {...field('contactNumber')}/>{message('contactNumber')}</div>
    <label className="form-label" htmlFor="address">주소</label><AddressField value={values.address} invalid={check.error('address')} onBlur={()=>check.blur('address')} onChange={value=>{check.change('address');setValues(v=>({...v,address:value}))}}/>
    <span className="form-label">납품 소요일</span><div><div className="choice-buttons choice-days" role="group" aria-label="납품 소요일">{Array.from({length:8},(_,i)=><button key={i} type="button" aria-pressed={Number(values.deliveryLeadDays)===i} onClick={()=>{setValues(v=>({...v,deliveryLeadDays:String(i)}));check.touchField('deliveryLeadDays')}}>{i===0?'당일':i+'일'}</button>)}</div>{message('deliveryLeadDays')}</div>
    <span className="form-label">운영 상태</span><div className="choice-buttons" role="group" aria-label="운영 상태">{[['Y','활성'],['N','비활성']].map(([value,label])=><button key={value} type="button" aria-pressed={values.isActive===value} onClick={()=>setValues(v=>({...v,isActive:value}))}>{label}</button>)}</div>
    {error && <p className="fb-form-error" role="alert">{error}</p>}<div className="form-actions"><Link className="btn btn-light" to={editing ? `/farms/${farmId}` : '/farms'}>취소</Link><button className="btn btn-primary" disabled={saving}>{saving ? '저장 중…' : '저장'}</button></div>
  </form></section></>;
}
