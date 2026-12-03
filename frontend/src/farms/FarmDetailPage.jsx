import DeleteConfirmCard from '../common/components/DeleteConfirmCard.jsx';
import {useEffect, useState} from 'react';
/*
 * 농가 한 건의 기본 정보를 표시하는 상세 화면이다.
 * 수신 위치: useParams()의 farmId로 농가를 조회하고 사료 보유량·소비량 탭으로 연결한다.
 */
import {Link, useNavigate, useParams} from 'react-router';
import PageHeader from '../common/components/PageHeader.jsx';
import FarmSubPageLayout from './FarmSubPageLayout.jsx';
import StatusBadge from '../common/components/StatusBadge.jsx';
import {deleteFarm, getFarm} from '../api/farmApi.js';

export default function FarmDetailPage({view='detail'}) {
  const {farmId} = useParams(), navigate = useNavigate(), [farm, setFarm] = useState(null), [error, setError] = useState(''), [checked, setChecked] = useState(false);
  useEffect(() => { getFarm(farmId).then(setFarm).catch(e => setError(e.message)); }, [farmId]);
  if (error) return <div className="inline-alert danger">{error}</div>;
  if (!farm) return <div className="page-loading">농가 정보를 불러오는 중…</div>;
  if (view === 'delete') return <><PageHeader eyebrow="FARMS / DELETE" title="농가 삭제" back={`/farms/${farmId}`}/><DeleteConfirmCard title="이 농가를 삭제하시겠습니까?" targetName={farm.name} details={farm.address} warning="연결된 업무 기록이 있으면 삭제할 수 없습니다. 삭제 후 복구할 수 없습니다." onCancel={()=>navigate(`/farms/${farmId}`)} onConfirm={async()=>{await deleteFarm(farmId);navigate('/farms',{replace:true})}}/></>;
  return <FarmSubPageLayout eyebrow="FARMS / DETAIL" title="기본 정보" description="농가 상세 정보를 확인합니다." actions={<><Link className="btn btn-outline-secondary" to={`/farms/${farmId}/update`}>수정</Link><Link className="btn btn-outline-danger" to={`/farms/${farmId}/delete`}>삭제</Link></>}><section className="panel"><dl className="detail-grid"><div><dt>농가명</dt><dd>{farm.name}</dd></div><div><dt>연락처</dt><dd>{farm.phone || '—'}</dd></div><div><dt>주소</dt><dd>{farm.address || '—'}</dd></div><div><dt>납품 소요일</dt><dd>{farm.deliveryLeadDays ?? 0}일</dd></div><div><dt>운영 상태</dt><dd><StatusBadge value={farm.isActive === 'Y' ? '활성' : '비활성'} /></dd></div></dl></section></FarmSubPageLayout>;
}
