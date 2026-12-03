import {Link} from 'react-router';
/*
 * 사업자·계정 목록을 공통 컬럼 정의에 따라 렌더링하는 테이블 컴포넌트이다.
 * 전달 파라미터: rows(표시 데이터), columns(컬럼 정의), base 또는 빈 목록 문구
 */
import {ArrowUpRight} from "lucide-react";

import {activeStates} from '../../rules/accountRules.js';
import StatusBadge from '../../common/components/StatusBadge.jsx';


export function State({isActive}){
  const value=activeStates[isActive]||'상태 미상';
  return <StatusBadge value={value} tone={isActive==='Y'?'green':'gray'}/>;
}
export function RegistryTable({columns,rows,empty='표시할 기록이 없습니다.'}){
  return rows.length?<div className="registry-scroll"><table className="registry-table"><thead><tr>{columns.map(([label])=><th key={label} scope="col">{label}</th>)}</tr></thead><tbody>{rows.map(row=><tr key={row.id}>{columns.map(([label,render])=><td key={label} data-label={label}>{render(row)}</td>)}</tr>)}</tbody></table></div>:<p className="registry-empty">{empty}</p>;
}
export const businessLink=business=><Link className="registry-link" to={'/master/businesses/'+business.id}>{business.businessName}<ArrowUpRight size={14}/></Link>;
export const formatNo=value=>String(value||'').replaceAll('-','').replace(/^(\d{3})(\d{2})(\d{5})$/,'$1-$2-$3');
