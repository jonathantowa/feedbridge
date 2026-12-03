import {useEffect, useState} from 'react';
/*
 * 농가 전체 목록 화면이다.
 * 수신 위치: 농가 API 응답을 상태로 받고, 검색어·활성 상태로 목록을 필터링한다.
 */
import {Link} from 'react-router';
import {Plus} from 'lucide-react';
import PageHeader from '../common/components/PageHeader.jsx';
import ResponsiveList from '../common/components/ResponsiveList.jsx';
import EmptyState from '../common/components/EmptyState.jsx';
import {getFarms} from '../api/farmApi.js';
import {farmsConfig} from './farmsConfig.js';

export default function FarmListPage() {
  const [farms, setFarms] = useState([]), [error, setError] = useState('');
  useEffect(() => { getFarms().then(setFarms).catch(e => setError(e.message)); }, []);
  const [query,setQuery]=useState(''),[status,setStatus]=useState('');
  const visible=farms.filter(row=>(!query||[row.name,row.code,row.phone,row.address].some(value=>String(value||'').toLowerCase().includes(query.toLowerCase())))&&(!status||row.isActive===status));
  return <>
    <PageHeader eyebrow={farmsConfig.english} title={farmsConfig.title} description={farmsConfig.description}
      actions={<Link className="btn btn-primary" to="/farms/new"><Plus size={18}/>농가 등록</Link>} />
    <section className="panel list-panel">
      <div className="panel-heading"><h2>농가 목록 <span className="count-label">{farms.length}</span></h2></div>
      <div className="feature-list-toolbar"><input className="form-control" aria-label="농가 검색" placeholder="농가 검색" value={query} onChange={event=>setQuery(event.target.value)}/><select className="form-select" aria-label="운영 상태 필터" value={status} onChange={event=>setStatus(event.target.value)}><option value="">전체 상태</option><option value="Y">활성</option><option value="N">비활성</option></select><button type="button" className="btn btn-light" onClick={()=>{setQuery('');setStatus('');}}>초기화</button></div>
      {error ? <div className="inline-alert danger">{error}</div> : farms.length ?
        <ResponsiveList rows={visible} columns={farmsConfig.columns} base="/farms" caption="농가 목록"/> :
        <EmptyState action="농가 등록" to="/farms/new"/>}
    </section>
  </>;
}
