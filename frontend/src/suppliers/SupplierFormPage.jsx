import {useRef} from 'react';
import AddressField from '../common/components/AddressField.jsx';
import {formatPhone,phoneError,addressError} from '../common/utils/inputRules.js';
import {useFieldChecks} from '../common/hooks/useFieldChecks.js';
import {useEffect, useState} from 'react';
/*
 * 공급업체 등록·수정 화면이다.
 * 수신 위치: useParams()의 supplierId를 받고, 폼 제출 시 supplierApi 생성·수정 함수를 호출한다.
 */
import {Link, useNavigate, useParams} from 'react-router';
import PageHeader from '../common/components/PageHeader.jsx';
import {createSupplier, getSupplier, updateSupplier} from '../api/supplierApi.js';

export default function SupplierFormPage({mode='create'}) {
  const {supplierId} = useParams(), navigate = useNavigate(), editing = mode === 'update';
  const [values, setValues] = useState({supplierName:'', contactNumber:'', address:'', isActive:'Y'});
  const [error, setError] = useState(''), [saving, setSaving] = useState(false);
  useEffect(() => { if (editing) getSupplier(supplierId).then(row => setValues({supplierName:row.name || '', contactNumber:row.phone || '', address:row.address || '', isActive:row.isActive || 'Y'})).catch(e => setError(e.message)); }, [editing, supplierId]);
  const formRef=useRef(null),errors={};
  if(!values.supplierName.trim())errors.supplierName='공급업체명을 입력해 주세요.';
  const phone=phoneError(values.contactNumber),address=addressError(values.address);if(phone)errors.contactNumber=phone;if(address)errors.address=address;
  const check=useFieldChecks(values,errors);
  const field=key=>({onBlur:()=>check.blur(key),'aria-invalid':!!check.error(key),'aria-describedby':check.error(key)?key+'-error':undefined});
  const message=key=>check.error(key)?<p className="field-error" id={key+'-error'} role="alert">{check.error(key)}</p>:null;
  function change(event){const{name,value}=event.target;check.change(name);if(name==='contactNumber'&&/[^0-9-]/.test(value))check.touchField(name);setValues(v=>({...v,[name]:name==='contactNumber'?formatPhone(value):value}))}
  async function submit(event) {
    event.preventDefault();
    if(saving||!check.submit(formRef.current))return;
    setSaving(true); setError('');
    try { const row = editing ? await updateSupplier(supplierId, {...values, name:values.supplierName, phone:values.contactNumber}) : await createSupplier({...values, name:values.supplierName, phone:values.contactNumber}); navigate(`/suppliers/${row.id}`, {replace:true}); }
    catch (e) { setError(e.message); } finally { setSaving(false); }
  }
  return <><PageHeader eyebrow={`SUPPLIERS / ${editing ? 'UPDATE' : 'CREATE'}`} title={`공급업체 ${editing ? '수정' : '등록'}`} back={editing ? `/suppliers/${supplierId}` : '/suppliers'}/><section className="panel form-panel"><form className="entity-form validated-business-form" ref={formRef} onSubmit={submit} noValidate>
    <label className="form-label" htmlFor="supplierName">공급업체명</label><div><input className="form-control" id="supplierName" name="supplierName" value={values.supplierName} onChange={change} placeholder="예: 대구 사료공급" {...field('supplierName')}/>{message('supplierName')}</div>
    <label className="form-label" htmlFor="contactNumber">연락처</label><div><input className="form-control" id="contactNumber" name="contactNumber" type="tel" inputMode="tel" value={values.contactNumber} onChange={change} placeholder="예: 053-123-4567" {...field('contactNumber')}/>{message('contactNumber')}</div>
    <label className="form-label" htmlFor="address">주소</label><AddressField value={values.address} invalid={check.error('address')} onBlur={()=>check.blur('address')} onChange={address=>{check.change('address');setValues(v=>({...v,address}))}}/>
    <span className="form-label">운영 상태</span><div className="choice-buttons" role="group" aria-label="운영 상태">{[['Y','활성'],['N','비활성']].map(([value,label])=><button key={value} type="button" aria-pressed={values.isActive===value} onClick={()=>setValues(v=>({...v,isActive:value}))}>{label}</button>)}</div>
    {error && <p className="fb-form-error" role="alert">{error}</p>}<div className="form-actions"><Link className="btn btn-light" to={editing ? `/suppliers/${supplierId}` : '/suppliers'}>취소</Link><button className="btn btn-primary" disabled={saving}>{saving ? '저장 중…' : '저장'}</button></div>
  </form></section></>;
}
