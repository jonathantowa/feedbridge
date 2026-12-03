import './SupplierDetail.css';
import DeleteConfirmCard from '../common/components/DeleteConfirmCard.jsx';
import {useEffect, useState} from 'react';
/*
 * 공급업체 한 건의 상세·수정·삭제 화면이다.
 * 수신 위치: useParams()의 supplierId로 공급업체를 조회하고 삭제 후 목록으로 이동한다.
 */
import {Link, useNavigate, useParams} from 'react-router';
import PageHeader from '../common/components/PageHeader.jsx';
import StatusBadge from '../common/components/StatusBadge.jsx';
import {deleteSupplier, getSupplier} from '../api/supplierApi.js';

export default function SupplierDetailPage({view='detail'}) {
  const {supplierId} = useParams(), navigate = useNavigate(), [supplier, setSupplier] = useState(null), [error, setError] = useState(''), [checked, setChecked] = useState(false);
  useEffect(() => { getSupplier(supplierId).then(setSupplier).catch(e => setError(e.message)); }, [supplierId]);
  if (error) return <div className="inline-alert danger">{error}</div>;
  if (!supplier) return <div className="page-loading">공급업체 정보를 불러오는 중…</div>;
  if (view === 'delete') return <><PageHeader eyebrow="SUPPLIERS / DELETE" title="공급업체 삭제" back={`/suppliers/${supplierId}`}/><DeleteConfirmCard title="이 공급업체를 삭제하시겠습니까?" targetName={supplier.name} details={supplier.address} warning="연결된 업무 기록이 있으면 삭제할 수 없습니다. 삭제 후 복구할 수 없습니다." onCancel={()=>navigate(`/suppliers/${supplierId}`)} onConfirm={async()=>{await deleteSupplier(supplierId);navigate('/suppliers',{replace:true})}}/></>;
  return <><PageHeader eyebrow="SUPPLIERS / DETAIL" title={supplier.name} description="공급업체 상세 정보를 확인합니다." back="/suppliers" actions={<><Link className="btn btn-outline-secondary" to={`/suppliers/${supplierId}/update`}>수정</Link><Link className="btn btn-outline-danger" to={`/suppliers/${supplierId}/delete`}>삭제</Link></>}/><section className="panel supplier-detail-card"><div className="supplier-detail-summary"><div><span className="supplier-detail-caption">공급업체 정보</span><h2>{supplier.name}</h2></div><StatusBadge value={supplier.isActive==='Y'?'Y':'N'}/></div><dl className="supplier-detail-facts"><div><dt>연락처</dt><dd>{supplier.phone?<a href={`tel:${supplier.phone}`}>{supplier.phone}</a>:'연락처 미등록'}</dd></div><div><dt>주소</dt><dd>{supplier.address||'주소 미등록'}</dd></div></dl></section></>;
}
