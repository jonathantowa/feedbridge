import {Link} from 'react-router';
/*
 * 마스터 대시보드이다.
 * 수신 위치: useMaster()로 사업자·계정 데이터를 받고 활성 상태와 사업자별 현황을 집계한다.
 */
import {Building2,UsersRound,ShieldAlert,ArrowUpRight,Plus} from 'lucide-react';
import {useMaster} from './MasterLayout.jsx';


import {ton} from '../common/utils/format.js';

import {State,RegistryTable,businessLink} from "./components/RegistryTable.jsx";
export default function MasterOverview(){
  const {businesses,accounts}=useMaster();
  const activeBusinesses=businesses.filter(row=>row.isActive==='Y').length,inactiveBusinesses=businesses.length-activeBusinesses;
  const inactiveAccounts=accounts.filter(row=>row.isActive!=='Y').length;
  return <><div className="page-heading"><div><span className="section-kicker"><i/>PLATFORM OPERATIONS</span><h1>마스터 운영 현황</h1><p className="page-description">사업자와 계정의 활성 상태 및 운영 규모를 확인하세요.</p></div><Link className="btn btn-primary" to="/master/businesses/new"><Plus size={17}/>사업자 등록</Link></div>
    <div className="metric-grid">{[['등록 사업자',businesses.length,'곳',Building2,'/master/businesses'],['활성 사업자',activeBusinesses,'곳',Building2,'/master/businesses?isActive=Y'],['비활성 사업자',inactiveBusinesses,'곳',ShieldAlert,'/master/businesses?isActive=N'],['활성 계정',accounts.length-inactiveAccounts,'개',UsersRound,'/master/accounts?isActive=Y']].map(([label,value,unit,ItemIcon,to])=><Link to={to} key={label} className="metric-card"><div className="metric-top">{label}<ItemIcon size={19}/></div><div className="metric-value">{value}<small>{unit}</small></div></Link>)}</div>
    <section className="panel"><div className="panel-heading"><div><h2>사업자별 운영 현황</h2><p>등록 순 · 사업자 활성 상태와 품목·주문·재고</p></div><Link className="text-link" to="/master/businesses">전체 보기 <ArrowUpRight size={15}/></Link></div><RegistryTable rows={businesses} columns={[[ '사업자',businessLink],['사용 상태',row=><State isActive={row.isActive}/>],['상품',row=>`${row.products||0}개`],['주문',row=>`${row.orders||0}건`],['현재 재고',row=>ton(row.stock)],['등록일',row=>row.createdAt?.slice(0,10)||'—']]}/></section>
    <div className="master-links"><Link to="/master/accounts?isActive=N"><ShieldAlert/><span><b>비활성 계정 {inactiveAccounts}개</b><small>상세에서 계정 활성 상태를 확인하고 다시 활성화할 수 있습니다.</small></span><ArrowUpRight/></Link><Link to="/master/accounts/new"><UsersRound/><span><b>사업자 계정 발급</b><small>활성 사업자에 로그인 계정을 발급합니다.</small></span><ArrowUpRight/></Link></div></>;
}
