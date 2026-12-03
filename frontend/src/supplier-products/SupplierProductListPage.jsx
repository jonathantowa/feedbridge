import './SupplierProductPresentation.css';
import StatusBadge from '../common/components/StatusBadge.jsx';
import DeleteConfirmCard from '../common/components/DeleteConfirmCard.jsx';
import {useEffect, useState} from 'react';
/*
 * 공급업체별 상품 목록·등록·수정·상세·비활성화 화면을 함께 처리하는 컴포넌트이다.
 * 수신 위치: useParams()의 supplierProductId와 view props로 현재 화면과 대상을 결정한다.
 */
import {Link, useNavigate, useParams} from 'react-router';
import {Plus} from 'lucide-react';
import PageHeader from '../common/components/PageHeader.jsx';
import ResponsiveList from '../common/components/ResponsiveList.jsx';
import EmptyState from '../common/components/EmptyState.jsx';
import {createSupplierProduct, deactivateSupplierProduct, getSupplierProduct, getSupplierProducts, updateSupplierProduct} from '../api/supplierProductApi.js';
import {getProducts} from '../api/productApi.js';
import {getSuppliers} from '../api/supplierApi.js';
import {supplierProductsConfig} from './supplierProductsConfig.js';

export default function SupplierProductListPage({view='list'}) {
  const {supplierProductId} = useParams();
  if (view === 'create' || view === 'update') return <SupplierProductForm mode={view === 'update' ? 'update' : 'create'} id={supplierProductId}/>;
  if (view === 'detail' || view === 'delete') return <SupplierProductDetail id={supplierProductId} deleting={view === 'delete'}/>;
  return <SupplierProductIndex/>;
}

function SupplierProductIndex() {
  const [rows, setRows] = useState([]), [error, setError] = useState('');
  useEffect(() => {
    Promise.all([getSupplierProducts(), getSuppliers(), getProducts()]).then(([records, suppliers, products]) => {
      const supplierNames = new Map(suppliers.map(item => [String(item.id), item.name]));
      const productNames = new Map(products.map(item => [String(item.id), item.name]));
      setRows(records.map(row => ({...row,
        supplierName: supplierNames.get(String(row.supplierId)) || `공급업체 ${row.supplierId}`,
        productName: productNames.get(String(row.productId)) || `상품 ${row.productId}`
      })));
    }).catch(e => setError(e.message));
  }, []);
  const listColumns = supplierProductsConfig.columns.map(column => column.key === 'supplierId'
    ? {...column, key: 'supplierName', type: 'text'}
    : column.key === 'productId' ? {...column, key: 'productName', type: 'text'} : column);
  return <>
    <PageHeader eyebrow={supplierProductsConfig.english} title={supplierProductsConfig.title} description={supplierProductsConfig.description}
      actions={<Link className="btn btn-primary" to="/supplier-products/new"><Plus size={18}/>공급상품 등록</Link>} />
    <section className="panel list-panel supplier-product-list">
      <div className="panel-heading"><h2>공급상품 목록 <span className="count-label">{rows.length}</span></h2></div>
      {error ? <div className="inline-alert danger">{error}</div> : rows.length ?
        <ResponsiveList rows={rows} columns={listColumns} base="/supplier-products" caption="공급상품 목록"/> :
        <EmptyState action="공급상품 등록" to="/supplier-products/new"/>}
    </section>
  </>;
}

function SupplierProductForm({mode, id}) {
  const navigate = useNavigate(), editing = mode === 'update';
  const [values, setValues] = useState({supplierId:'', productId:'', leadTimeDays:'0', isActive:'Y'});
  const [existing,setExisting]=useState([]),[ready,setReady]=useState(false);
  const duplicate=existing.find(r=>String(r.supplierId)===String(values.supplierId)&&String(r.productId)===String(values.productId)&&String(r.id)!==String(id));
  const [suppliers, setSuppliers] = useState([]), [products, setProducts] = useState([]), [error, setError] = useState(''), [saving, setSaving] = useState(false);
  useEffect(() => { Promise.all([getSuppliers(), getProducts(), editing ? getSupplierProduct(id) : Promise.resolve(null),getSupplierProducts()]).then(([s, p, row, links]) => { setSuppliers(s); setProducts(p);setExisting(links);setReady(true); if (row) setValues({supplierId:row.supplierId, productId:row.productId, leadTimeDays:String(row.leadTimeDays || 0), isActive:row.isActive || 'Y'}); }).catch(e => setError(e.message)); }, [editing, id]);
  const stageOf=p=>{const v=(p?.feedingStage||p?.name||'').replaceAll(' ','');return /LATE_FATTENING|비육후/.test(v)?'비육후기':/EARLY_FATTENING|비육전/.test(v)?'비육전기':/GROWING|육성/.test(v)?'육성기':''};
  const feedOf=p=>/사일/.test(p?.name||'')?'옥수수 사일리지':/배합/.test(p?.name||'')?'배합사료':/볏짚/.test(p?.name||'')?'볏짚':'';
  const selected=products.find(p=>String(p.id)===String(values.productId));
  const [chosenStage,setChosenStage]=useState(''),[chosenFeed,setChosenFeed]=useState('');
  const stage=chosenStage||stageOf(selected),feed=chosenFeed||feedOf(selected);
  const supplier=suppliers.find(s=>String(s.id)===String(values.supplierId));
  const eligible=products.filter(p=>supplier&&String(p.businessId)===String(supplier.businessId)&&(p.isActive!=='N'||String(p.id)===String(values.productId)));
  function choose(nextStage,nextFeed){if(editing)return;setChosenStage(nextStage);setChosenFeed(nextFeed);const matches=eligible.filter(p=>stageOf(p)===nextStage&&feedOf(p)===nextFeed);setValues(v=>({...v,productId:matches.length===1?matches[0].id:''}));}
  const change = event => {const {name,value}=event.target;if(name==='supplierId'){if(editing)return;setChosenStage('');setChosenFeed('');setValues(v=>({...v,supplierId:value,productId:''}));}else setValues(previous => ({...previous,[name]:value}));};
  async function submit(event) { event.preventDefault(); if(saving||!ready)return;if(duplicate)return setError('이미 등록된 공급상품입니다. 기존 연결을 수정해 주세요.'); if (!values.supplierId || !values.productId) return setError('공급업체와 상품을 선택해 주세요.'); if(!Number.isInteger(Number(values.leadTimeDays))||Number(values.leadTimeDays)<0||Number(values.leadTimeDays)>7)return setError('납품 소요일은 0~7일 중 선택해 주세요.'); setSaving(true); setError(''); try { const row = editing ? await updateSupplierProduct(id, values) : await createSupplierProduct(values); navigate(`/supplier-products/${row.id}`, {replace:true}); } catch(e) { setError(e.message); } finally { setSaving(false); } }
  return <><PageHeader eyebrow={`SUPPLIER PRODUCTS / ${editing ? 'UPDATE' : 'CREATE'}`} title={`공급 상품 ${editing ? '수정' : '등록'}`} back={editing ? `/supplier-products/${id}` : '/supplier-products'}/><section className="panel form-panel"><form className="entity-form" onSubmit={submit} noValidate><label className="form-label" htmlFor="supplierId">공급업체</label><select className="form-select" id="supplierId" name="supplierId" value={values.supplierId} onChange={change} disabled={editing}><option value="">공급업체 선택</option>{suppliers.map(row => <option key={row.id} value={row.id}>{row.name}</option>)}</select><fieldset className="choice-field"><legend>사육 단계</legend><div className="choice-buttons">{['육성기','비육전기','비육후기'].map(x=><button type="button" key={x} aria-pressed={stage===x} disabled={editing||!supplier} onClick={()=>choose(x,feed)}>{x}</button>)}</div></fieldset><fieldset className="choice-field"><legend>사료 종류</legend><div className="choice-buttons">{['옥수수 사일리지','배합사료','볏짚'].map(x=><button type="button" key={x} aria-pressed={feed===x} disabled={editing||!supplier} onClick={()=>choose(stage,x)}>{x}</button>)}</div></fieldset><p className="product-match" role="status">{selected?`${selected.name}${editing?' · 공급업체와 상품은 변경할 수 없습니다. 납품 소요일과 연결 상태만 수정해 주세요.':''}`:!supplier?'공급업체를 먼저 선택해 주세요.':stage&&feed?'해당 조합의 상품을 하나로 확인할 수 없습니다. 상품 등록 정보를 확인해 주세요.':'사육 단계와 사료 종류를 선택해 주세요.'}</p>{duplicate&&<div className="inline-alert danger" role="alert" style={{gridColumn:'1 / -1',fontSize:15,lineHeight:1.7,padding:18}}>이미 등록된 공급상품입니다. {duplicate.isActive==='N'?'공급 중단된 연결을 다시 활성화해 주세요.':'기존 연결에서 납품 소요일이나 상태를 수정해 주세요.'} <Link to={`/supplier-products/${duplicate.id}/update`}>기존 공급상품 수정 →</Link></div>}<fieldset className="choice-field"><legend>납품 소요일</legend><div className="choice-buttons choice-days">{Array.from({length:8},(_,i)=><button type="button" key={i} aria-pressed={Number(values.leadTimeDays)===i} onClick={()=>setValues(v=>({...v,leadTimeDays:String(i)}))}>{i===0?'당일':i+'일'}</button>)}</div></fieldset><span className="form-label">연결 상태</span><div className="choice-buttons" role="group" aria-label="연결 상태">{[['Y','활성'],['N','비활성']].map(([value,label])=><button key={value} type="button" aria-pressed={values.isActive===value} onClick={()=>setValues(v=>({...v,isActive:value}))}>{label}</button>)}</div>{error && <p className="fb-form-error" role="alert">{error}</p>}<div className="form-actions"><Link className="btn btn-light" to={editing ? `/supplier-products/${id}` : '/supplier-products'}>취소</Link><button className="btn btn-primary" disabled={saving||!ready||!!duplicate}>{saving ? '저장 중…' : '저장'}</button></div></form></section></>;
}

function SupplierProductDetail({id, deleting}) {
  const navigate = useNavigate(), [row, setRow] = useState(null), [suppliers, setSuppliers] = useState([]), [products, setProducts] = useState([]), [error, setError] = useState(''), [checked, setChecked] = useState(false);
  useEffect(() => { Promise.all([getSupplierProduct(id), getSuppliers(), getProducts()]).then(([item, s, p]) => { setRow(item); setSuppliers(s); setProducts(p); }).catch(e => setError(e.message)); }, [id]);
  if (error) return <div className="inline-alert danger">{error}</div>;
  if (!row) return <div className="page-loading">공급상품 정보를 불러오는 중…</div>;
  const supplier = suppliers.find(item => String(item.id) === String(row.supplierId))?.name || row.supplierId;
  const product = products.find(item => String(item.id) === String(row.productId))?.name || row.productId;
  if (deleting) return <><PageHeader eyebrow="SUPPLIER PRODUCTS / SUSPEND" title="공급상품 공급 중단" back={`/supplier-products/${id}`}/><DeleteConfirmCard title="이 상품의 공급을 중단하시겠습니까?" targetName={`${supplier} · ${product}`} warning="기존 연결 기록은 유지됩니다. 공급이 가능해지면 수정 화면에서 공급을 재개할 수 있습니다." action="공급 중단 확정" onCancel={()=>navigate(`/supplier-products/${id}`)} onConfirm={async()=>{await deactivateSupplierProduct(id);navigate('/supplier-products',{replace:true})}}/></>;
  return <><PageHeader eyebrow="SUPPLIER PRODUCTS / DETAIL" title="공급상품 상세" back="/supplier-products" actions={<><Link className="btn btn-outline-secondary" to={`/supplier-products/${id}/update`}>수정</Link><Link className="btn btn-outline-danger" to={`/supplier-products/${id}/delete`}>공급 중단</Link></>}/><section className="panel supply-product-detail"><div className="supply-product-parties"><div><span>공급업체</span><h2>{supplier}</h2></div><div><span>사료 상품</span><h2>{product}</h2></div></div><dl className="supply-product-facts"><div><dt>납품 소요일</dt><dd>{Number(row.leadTimeDays)===0?'당일':`${row.leadTimeDays??0}일`}</dd></div><div><dt>공급 상태</dt><dd><StatusBadge value={row.isActive}/></dd></div></dl></section></>;
}
