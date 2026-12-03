import {useEffect, useState} from 'react';
/*
 * 공급업체 전체 목록 화면이다.
 * 수신 위치: 공급업체 API 응답을 상태로 받고, 목록·등록·상세 화면 경로를 연결한다.
 */
import {Link} from 'react-router';
import {Plus} from 'lucide-react';
import PageHeader from '../common/components/PageHeader.jsx';
import ResponsiveList from '../common/components/ResponsiveList.jsx';
import EmptyState from '../common/components/EmptyState.jsx';
import {getSuppliers} from '../api/supplierApi.js';
import {suppliersConfig} from './suppliersConfig.js';

export default function SupplierListPage() {
  const [suppliers, setSuppliers] = useState([]), [error, setError] = useState('');
  useEffect(() => { getSuppliers().then(setSuppliers).catch(e => setError(e.message)); }, []);
  const [query,setQuery]=useState(''),[status,setStatus]=useState('');
  const visible=suppliers.filter(row=>(!query||[row.name,row.code,row.phone,row.address].some(value=>String(value||'').toLowerCase().includes(query.toLowerCase())))&&(!status||row.isActive===status));
  return <>
    <PageHeader eyebrow={suppliersConfig.english} title={suppliersConfig.title} description={suppliersConfig.description}
      actions={<Link className="btn btn-primary" to="/suppliers/new"><Plus size={18}/>공급업체 등록</Link>} />
    <section className="panel list-panel">
      <div className="panel-heading"><h2>공급업체 목록 <span className="count-label">{suppliers.length}</span></h2></div>
      <div className="feature-list-toolbar"><input className="form-control" aria-label="공급업체 검색" placeholder="공급업체 검색" value={query} onChange={event=>setQuery(event.target.value)}/><select className="form-select" aria-label="운영 상태 필터" value={status} onChange={event=>setStatus(event.target.value)}><option value="">전체 상태</option><option value="Y">활성</option><option value="N">비활성</option></select><button type="button" className="btn btn-light" onClick={()=>{setQuery('');setStatus('');}}>초기화</button></div>
      {error ? <div className="inline-alert danger">{error}</div> : suppliers.length ?
        <ResponsiveList rows={visible} columns={suppliersConfig.columns} base="/suppliers" caption="공급업체 목록"/> :
        <EmptyState action="공급업체 등록" to="/suppliers/new"/>}
    </section>
  </>;
}
