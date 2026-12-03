
import {Link,useParams} from "react-router";
/*
 * 사업자 한 건의 상세·수정·상태 변경·삭제 화면이다.
 * 수신 위치: useParams()의 id와 useMaster()의 businesses·accounts를 연결한다.
 */
import {Plus,KeyRound,ShieldCheck,Trash2} from "lucide-react";
import {useMaster} from './MasterLayout.jsx';
import {RegistryTable,State,formatNo} from "./components/RegistryTable.jsx";
import {activeStates,roleNames} from "../rules/businessRules.js";

import {useSession} from '../auth/session.jsx';

import {ton} from '../common/utils/format.js';
import PageHeader from '../common/components/PageHeader.jsx';
import Icon from '../common/components/Icon.jsx';


import {root,head,accountCols,Missing,EffectiveAccess} from "./components/DirectoryUi.jsx";
export default function BusinessDetailPage(){
  const kind='businesses';
  // URL :id와 Master Context의 사업자 목록을 연결해 선택한 상세 대상을 찾는다.
  const {id}=useParams(),ctx=useMaster(),record=ctx[kind].find(row=>row.id===id),{user}=useSession(),business=kind==='businesses';
  if(!record)return <Missing kind={kind}/>;
  const to=root(kind)+'/'+id,active=record.isActive==='Y',isCurrentAccount=String(record.id)===String(user.id),canManageStatus=business||!isCurrentAccount;
  const businessRecord=business?record:ctx.businesses.find(row=>row.id===record.businessId);
  const canEdit=active&&canManageStatus;
  const facts=business?[
    ['사업자등록번호',formatNo(record.businessNumber)],['사업자명',record.businessName],['연락처',record.contactNumber||'미등록'],
    ['주소',record.address||'미등록'],['등록일',record.createdAt?.slice(0,10)||'—'],
  ]:[
    ['로그인 ID',record.loginId],['계정 역할',roleNames[record.role]||'미지정'],['소속 사업자',record.businessName||'플랫폼'],
    ['계정 상태',activeStates[record.isActive]||'상태 미상'],['등록일',record.createdAt?.slice(0,10)||'—'],
  ];
  return <>{head(kind)}<PageHeader eyebrow={business?'BUSINESS PROFILE':'ACCOUNT PROFILE'} title={business?record.businessName:record.loginId} actions={<>
    <Link className="btn btn-outline-danger" to={to+'/delete'}><Trash2 size={16}/>사업자 삭제</Link>
    {canEdit&&<Link className="btn btn-outline-secondary" to={to+'/update'}>정보 수정</Link>}
    {canManageStatus&&<Link className={`btn ${active?'btn-outline-danger':'btn-outline-primary'}`} to={to+'/status'}><ShieldCheck size={16}/>{active?'비활성화':'활성화'}</Link>}
  </>}/>
    {!active&&<div className="inline-alert warning mb-4"><Icon name="Info" size={17}/>비활성 사업자의 소속 계정은 로그인할 수 없습니다.</div>}
    <section className="panel"><div className="panel-heading"><h2>기본 정보</h2><State isActive={record.isActive}/></div><div className="registry-detail"><dl>{facts.map(([label,value])=><div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}</dl>{!business&&<div className="mt-3"><span className="form-label d-block">현재 로그인 정책</span><EffectiveAccess account={{...record,businessActive:businessRecord?.isActive}}/></div>}</div></section>
    {business?<><div className="summary-strip mt-4">{[['등록 상품',`${record.products||0}개`],['거래 농가',`${record.farms||0}곳`],['누적 주문',`${record.orders||0}건`],['현재 재고',ton(record.stock||0)]].map(([label,value])=><div key={label}><span>{label}<strong>{value}</strong></span></div>)}</div><section className="panel"><div className="panel-heading"><h2>소속 계정</h2>{active&&<Link className="text-link" to={'/master/accounts/new?businessId='+id}><Plus size={15}/>계정 발급</Link>}</div><RegistryTable rows={ctx.accounts.filter(account=>account.businessId===id)} columns={accountCols()} empty="발급된 계정이 없습니다."/></section></>:<div className="panel mt-4 registry-detail"><Link className="text-link" to={isCurrentAccount?'/master/profile':to+'/reset-password'}><KeyRound size={17}/>{isCurrentAccount?'내 비밀번호 변경':'비밀번호 재설정'}</Link></div>}
  </>;
}

