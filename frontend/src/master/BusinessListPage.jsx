
import {Link,useSearchParams} from "react-router";
/*
 * 사업자 전체 목록과 검색·활성 상태 필터를 제공하는 마스터 화면이다.
 * 수신 위치: useMaster()의 businesses와 URL 쿼리 q, isActive를 사용한다.
 */
import {Plus,Search} from "lucide-react";
import {useMaster} from './MasterLayout.jsx';
import {RegistryTable,businessLink,State,formatNo} from './components/RegistryTable.jsx';
import {activeStates,roleNames} from "../rules/businessRules.js";




import PageHeader from '../common/components/PageHeader.jsx';



import {labelFor,root,accountCols} from "./components/DirectoryUi.jsx";
export default function BusinessListPage(){
  const kind='businesses';
  const ctx=useMaster(),[query,setQuery]=useSearchParams(),search=query.get('q')||'',activeFilter=query.get('isActive')||'';
  const businesses=kind==='businesses',states=activeStates,label=labelFor(kind);
  // 검색어·상태 필터를 URL 쿼리에 반영해 목록 새로고침 뒤에도 현재 조건을 유지한다.
  function set(key,value){const next=new URLSearchParams(query);if(value)next.set(key,value);else next.delete(key);setQuery(next,{replace:true});}
  const rows=ctx[kind].filter(row=>(!activeFilter||row.isActive===activeFilter)&&(
    (businesses?[row.businessName,row.businessNumber,row.contactNumber,row.address]:[row.loginId,row.businessName,roleNames[row.role]])
      .filter(Boolean).some(value=>String(value).toLowerCase().includes(search.trim().toLowerCase()))
  ));
  const columns=businesses?[
    ['사업자명',businessLink],['사업자등록번호',row=>formatNo(row.businessNumber)],['연락처',row=>row.contactNumber||'—'],
    ['주소',row=>row.address||'—'],['사용 상태',row=><State isActive={row.isActive}/>],['등록일',row=>row.createdAt?.slice(0,10)||'—'],
  ]:accountCols();
  return <><PageHeader eyebrow="MASTER WORKSPACE" title={`${label} 관리`} description={businesses?'사업자 기본 정보와 활성 여부를 관리합니다.':'로그인 계정의 역할·소속·활성 여부를 관리합니다.'} actions={<Link className="btn btn-primary" to={root(kind)+'/new'}><Plus size={17}/>{label} 등록</Link>}/>
    <section className="panel"><div className="panel-heading"><h2>{label} 목록 <span className="count-label">{rows.length}</span></h2></div><div className="registry-tools"><div className="search-field"><Search size={16}/><input aria-label={`${label} 검색`} value={search} placeholder={businesses?'사업자명·등록번호·연락처':'로그인 ID·사업자명·역할'} onChange={event=>set('q',event.target.value)}/></div><select className="form-select" aria-label="사용 상태 필터" value={activeFilter} onChange={event=>set('isActive',event.target.value)}><option value="">모든 상태</option>{Object.entries(states).map(([value,text])=><option key={value} value={value}>{text}</option>)}</select></div><RegistryTable rows={rows} columns={columns}/></section>
  </>;
}

