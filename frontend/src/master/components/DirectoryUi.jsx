
import {Link} from "react-router";
/*
 * 사업자·계정 화면에서 공통으로 사용하는 제목, 경로, 테이블 컬럼, 상태 표현 함수를 제공한다.
 */
import {ArrowLeft,ArrowUpRight} from "lucide-react";

import {State} from "./RegistryTable.jsx";
import {roleNames} from "../../rules/accountRules.js";






import StatusBadge from '../../common/components/StatusBadge.jsx';

export const labelFor=kind=>kind==='businesses'?'사업자':'계정';
export const root=kind=>'/master/'+kind;
export const head=(kind,tail='')=><Link className="back-link" to={root(kind)+tail}><ArrowLeft size={15}/>{tail?'상세로':'목록으로'}</Link>;
export function accountLink(account){return <Link className="registry-link" to={'/master/accounts/'+account.id}>{account.loginId}<ArrowUpRight size={14}/></Link>;}
export function accountCols(){return [['로그인 ID',accountLink],['역할',account=>roleNames[account.role]||'미지정'],['소속 사업자',account=>account.businessName||'플랫폼'],['계정 상태',account=><State isActive={account.isActive}/>],['로그인 가능 여부',account=><EffectiveAccess account={account}/>]];}
export function Missing({kind}){return <section className="panel registry-detail"><h2>기록을 찾을 수 없습니다.</h2><Link className="text-link" to={root(kind)}>목록으로</Link></section>;}
export function EffectiveAccess({account}){const allowed=account.isActive==='Y'&&(account.role==='MASTER'||account.businessActive==='Y');return <StatusBadge value={allowed?'로그인 가능':'로그인 차단'} tone={allowed?'green':'red'}/>;}

