import {useEffect, useState} from 'react';
/*
 * 선택한 농가의 사료 보유량 목록 화면이다.
 * 수신 위치: useParams()의 farmId를 getFarmFeedProfiles()에 전달한다.
 */
import {Link, useParams} from 'react-router';
import FarmSubPageLayout from './FarmSubPageLayout.jsx';
import {getFarmFeedProfiles} from '../api/farmFeedProfileApi.js';
import {getProducts} from '../api/productApi.js';

export default function FarmFeedProfileListPage() {
 const {farmId}=useParams();
 const [rows,setRows]=useState([]),[products,setProducts]=useState([]),[error,setError]=useState(''),[loading,setLoading]=useState(true);
 useEffect(()=>{
  let active=true;setRows([]);setError('');setLoading(true);
  Promise.all([getFarmFeedProfiles(farmId),getProducts()]).then(([records,items])=>{if(active){setRows(records);setProducts(items)}}).catch(e=>{if(active)setError(e.message)}).finally(()=>{if(active)setLoading(false)});
  return()=>{active=false};
 },[farmId]);
 const names=new Map(products.map(p=>[String(p.id),p.name]));
 return <FarmSubPageLayout eyebrow="FARMS / FEED PROFILES" title="사료 보유량" description="선택한 농가의 보고 보유량을 확인하고 등록합니다." actions={<Link className="btn btn-primary" to={`/farms/${farmId}/feed-profiles/new`}>보유량 등록</Link>}>
 <section className="panel list-panel overview-table">
 {loading?<p role="status" style={{padding:24}}>보유량을 조회하고 있습니다…</p>:error?<p className="inline-alert danger">{error}</p>:!rows.length?<div style={{padding:28}}><h2>이 농가에는 등록된 보유량이 없습니다.</h2><p>미등록은 재고 0kg을 뜻하지 않습니다. 실제 사료 보유량을 확인한 뒤 상품별로 등록해 주세요.</p><Link className="btn btn-primary" to={`/farms/${farmId}/feed-profiles/new`}>첫 보유량 등록</Link></div>:<table className="table"><thead><tr><th>상품</th><th>보고 잔량</th><th>보고 시각</th><th>작업</th></tr></thead><tbody>{rows.map(r=><tr key={r.id}><td>{names.get(String(r.productId))||`상품 ${r.productId}`}</td><td>{Number(r.reportedStockKg).toLocaleString()} kg</td><td>{r.reportedAt?.match(/\d{2}:\d{2}:\d{2}/)?.[0]||'—'}</td><td><Link to={`/farms/${farmId}/feed-profiles/${r.id}`}>상세</Link></td></tr>)}</tbody></table>}
 </section></FarmSubPageLayout>;
}
