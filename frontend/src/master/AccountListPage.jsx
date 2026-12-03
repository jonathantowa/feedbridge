import {Link,useSearchParams} from "react-router";
import {Plus,Search} from "lucide-react";
import {useMaster} from "./MasterLayout.jsx";
import {RegistryTable,businessLink,State,formatNo} from "./components/RegistryTable.jsx";
import {activeStates,roleNames} from "../rules/accountRules.js";
import PageHeader from "../common/components/PageHeader.jsx";
import {labelFor,root,accountCols} from "./components/DirectoryUi.jsx";
/*
 * 계정 목록 화면이다.
 * 전달 파라미터:
 * - 컴포넌트 props: 없음
 * - URL 쿼리 파라미터: q(검색어), isActive(계정 활성 상태)
 * 수신 위치:
 * - useMaster(): MasterLayout Context에 저장된 계정·사업자 목록을 받는다.
 * - useSearchParams(): 주소창의 q, isActive 검색 조건을 받는다.
 * 주석 적용 위치(이 코드 블록의 주석 포함 기준):
 * - 31행부터: kind, Context, URL 쿼리 파라미터 수신
 * - 54행부터: set() 함수의 URL 검색 조건 변경 처리
 * - 61행부터: 계정 목록 검색·활성 상태 필터링
 * - 67행부터: 테이블 컬럼 구성
 * - 77행: 계정 등록 화면 이동 경로
 * - 86행: 검색어 q 전달 위치
 * - 89행: 활성 상태 isActive 전달 위치
 * - 95행: 필터링 완료 목록을 테이블에 전달하는 위치
 * 참고:
 * - 이 페이지는 API를 직접 호출하지 않는다.
 * - MasterLayout이 API에서 받은 데이터를 ctx.accounts로 전달한다.
 */
export default function AccountListPage(){
  // 현재 페이지에서 관리할 데이터 종류를 계정으로 고정한다.
  const kind="accounts";
  // MasterLayout Context에서 계정 목록을 받는다.
  const ctx=useMaster();
  // URL 쿼리 파라미터를 읽고 변경하는 React Router Hook이다.
  const [query,setQuery]=useSearchParams();
  // 주소창의 ?q=값을 검색어로 받으며, 없으면 빈 문자열을 사용한다.
  const search=query.get("q")||"";
  // 주소창의 ?isActive=Y 또는 N 값을 활성 상태 필터로 받는다.
  const activeFilter=query.get("isActive")||"";
  // 현재 AccountListPage에서는 kind가 accounts이므로 false가 된다.
  const businesses=kind==="businesses";
  // 활성·비활성 상태 선택값과 화면 제목을 가져온다.
  const states=activeStates,label=labelFor(kind);
  /*
   * 검색 조건을 URL 쿼리 파라미터에 반영한다.
   * 입력:
   * - key: 변경할 쿼리 파라미터 이름
   * - value: 변경할 값
   * 처리:
   * - 값이 있으면 쿼리 파라미터를 추가·수정한다.
   * - 값이 없으면 해당 쿼리 파라미터를 제거한다.
   * - replace:true로 브라우저 방문 기록을 불필요하게 늘리지 않는다.
   */
  function set(key,value){
    const next=new URLSearchParams(query);
    if(value)next.set(key,value);
    else next.delete(key);
    setQuery(next,{replace:true});
  }
  // Context에서 받은 계정 목록을 검색어와 활성 상태 조건으로 필터링한다.
  const rows=ctx[kind].filter(row=>(!activeFilter||row.isActive===activeFilter)&&(
    (businesses?[row.businessName,row.businessNumber,row.contactNumber,row.address]:[row.loginId,row.businessName,roleNames[row.role]])
      .filter(Boolean)
      .some(value=>String(value).toLowerCase().includes(search.trim().toLowerCase()))
  ));
  // 계정 목록이므로 DirectoryUi의 계정 전용 테이블 컬럼 구성을 사용한다.
  const columns=businesses?[
    ["사업자명",businessLink],
    ["사업자등록번호",row=>formatNo(row.businessNumber)],
    ["연락처",row=>row.contactNumber||"—"],
    ["주소",row=>row.address||"—"],
    ["사용 상태",row=><State isActive={row.isActive}/>],
    ["등록일",row=>row.createdAt?.slice(0,10)||"—"],
  ]:accountCols();
  return <>
    {/* 계정 등록 화면 경로는 /master/accounts/new이다. */}
    <PageHeader eyebrow="MASTER WORKSPACE" title={`${label} 관리`} description={businesses?"사업자 기본 정보와 활성 여부를 관리합니다.":"로그인 계정의 역할·소속·활성 여부를 관리합니다."} actions={<Link className="btn btn-primary" to={root(kind)+"/new"}><Plus size={17}/>{label} 등록</Link>}/>
    <section className="panel">
      <div className="panel-heading">
        <h2>{label} 목록 <span className="count-label">{rows.length}</span></h2>
      </div>
      <div className="registry-tools">
        <div className="search-field">
          <Search size={16}/>
          {/* 입력값을 q 쿼리 파라미터에 저장하여 목록 검색에 사용한다. */}
          <input aria-label={`${label} 검색`} value={search} placeholder={businesses?"사업자명·등록번호·연락처":"로그인 ID·사업자명·역할"} onChange={event=>set("q",event.target.value)}/>
        </div>
        {/* 선택값을 isActive 쿼리 파라미터에 저장하여 활성 상태를 필터링한다. */}
        <select className="form-select" aria-label="사용 상태 필터" value={activeFilter} onChange={event=>set("isActive",event.target.value)}>
          <option value="">모든 상태</option>
          {Object.entries(states).map(([value,text])=><option key={value} value={value}>{text}</option>)}
        </select>
      </div>
      {/* 검색·필터링이 완료된 계정 목록과 컬럼 구성을 테이블에 전달한다. */}
      <RegistryTable rows={rows} columns={columns}/>
    </section>
  </>;
}
