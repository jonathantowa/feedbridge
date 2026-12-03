import {useEffect, useState} from 'react';
import {Link} from 'react-router';
import {Plus} from 'lucide-react';
import PageHeader from '../common/components/PageHeader.jsx';
import ResponsiveList from '../common/components/ResponsiveList.jsx';
import EmptyState from '../common/components/EmptyState.jsx';
import {getProducts} from '../api/productApi.js';
import {productsConfig} from './productsConfig.js';
/*
 * 상품 목록 조회 화면이다.
 * getProducts()가 ProductDTO JSON을 productApi의 공통 화면 형식으로 변환해 products 상태에 저장한다.
 * 주석 적용 위치: API 조회 12행, visible 필터 14행 기준
 */

export default function ProductListPage() {
  const [products, setProducts] = useState([]), [error, setError] = useState('');
  // 화면 최초 진입 시 GET /api/products 응답을 목록 상태로 저장한다.
  useEffect(() => { getProducts().then(setProducts).catch(e => setError(e.message)); }, []);
  const [query,setQuery]=useState(''),[status,setStatus]=useState('');
  const visible=products.filter(row=>(!query||[row.name,row.code,row.phone,row.address].some(value=>String(value||'').toLowerCase().includes(query.toLowerCase())))&&(!status||row.isActive===status));
  return <>
    <PageHeader eyebrow={productsConfig.english} title={productsConfig.title} description={productsConfig.description}
      actions={<Link className="btn btn-primary" to="/products/new"><Plus size={18}/>상품 등록</Link>} />
    <section className="panel list-panel">
      <div className="panel-heading"><h2>상품 목록 <span className="count-label">{products.length}</span></h2></div>
      <div className="feature-list-toolbar"><input className="form-control" aria-label="상품 검색" placeholder="상품 검색" value={query} onChange={event=>setQuery(event.target.value)}/><select className="form-select" aria-label="운영 상태 필터" value={status} onChange={event=>setStatus(event.target.value)}><option value="">전체 상태</option><option value="Y">활성</option><option value="N">비활성</option></select><button type="button" className="btn btn-light" onClick={()=>{setQuery('');setStatus('');}}>초기화</button></div>
      {error ? <div className="inline-alert danger">{error}</div> : products.length ?
        <ResponsiveList rows={visible} columns={productsConfig.columns} base="/products" caption="상품 목록"/> :
        <EmptyState action="상품 등록" to="/products/new"/>}
    </section>
  </>;
}
