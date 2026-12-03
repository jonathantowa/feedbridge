import {useEffect,useState,createContext,useContext} from 'react';
/*
 * 마스터 화면 전체의 사업자·계정 데이터를 조회해 Context로 제공하는 레이아웃이다.
 * 하위 목록·상세·입력 페이지는 useMaster()로 이 Context 데이터를 받는다.
 */
import {Link,NavLink,Outlet,useLocation,useNavigate} from 'react-router';
import {LayoutDashboard,Building2,UsersRound,LogOut,PanelTop,ChevronRight,KeyRound} from 'lucide-react';
import {api} from '../api/commonApi.js';
import {getAccounts} from '../api/accountApi.js';
import {getBusinesses} from '../api/businessApi.js';
import {useSession} from '../auth/session.jsx';
import Brand from '../common/components/Brand.jsx';

const MasterContext=createContext(null);
export const useMaster=()=>useContext(MasterContext);
const menu=[['/master/dashboard','운영 대시보드',LayoutDashboard],['/master/businesses','사업자 관리',Building2],['/master/accounts','로그인 계정 관리',UsersRound]];
const normalizeActive=value=>value===true?'Y':value===false?'N':value||'N';
function normalizeDirectory(value={}){
  const businesses=(value.businesses||[]).map(row=>({
    ...row,id:String(row.id??row.businessId??''),businessNumber:row.businessNumber??row.number??'',businessName:row.businessName??row.name??'',
    contactNumber:row.contactNumber??row.phone??'',address:row.address??'',isActive:normalizeActive(row.isActive??((row.status||row.businessStatus)==='ACTIVE'?'Y':'N')),createdAt:row.createdAt||'',
  }));
  const accounts=(value.accounts||[]).map(row=>({
    ...row,id:String(row.id??row.accountId??row.userId??''),loginId:row.loginId||'',role:row.role||row.type||row.accountType||'',businessId:row.businessId==null?'':String(row.businessId),
    businessName:row.businessName||businesses.find(business=>business.id===String(row.businessId??''))?.businessName||'',
    businessActive:businesses.find(business=>business.id===String(row.businessId??''))?.isActive||'N',
    isActive:normalizeActive(row.isActive??((row.status||row.accountStatus)==='ACTIVE'?'Y':'N')),createdAt:row.createdAt||'',
  }));
  return {...value,businesses,accounts};
}
export default function MasterLayout(){
  const {user,logout}=useSession(),location=useLocation(),navigate=useNavigate();
  const [directory,setDirectory]=useState(null),[error,setError]=useState('');
  function applyDirectory(value){setDirectory(normalizeDirectory(value));}
  function refresh({throwOnError=false}={}){return Promise.all([getBusinesses(),getAccounts()]).then(([businesses,accounts])=>{applyDirectory({businesses,accounts});setError('');}).catch(e=>{setError(e.message);if(throwOnError)throw e;});}
  useEffect(()=>{refresh();window.addEventListener('focus',refresh);return()=>window.removeEventListener('focus',refresh);},[]);
  useEffect(()=>{window.scrollTo(0,0);document.title='마스터 운영실 · FeedBridge';},[location.pathname]);
  async function leave(){try{await logout();navigate('/login',{replace:true});}catch(e){setError(e.message);}}
  const title=menu.find(([path])=>location.pathname.startsWith(path))?.[1]||'내 계정';
  return <div className="app-shell master-shell"><a className="skip-link" href="#master-main">본문 바로가기</a>
    <aside className="app-sidebar master-side"><div className="sidebar-inner"><div className="mast-brand"><Link to="/master/dashboard"><Brand/></Link></div>
      <div className="workspace-switch"><span className="workspace-avatar"><PanelTop size={19}/></span><span><strong>마스터 운영실</strong><small>플랫폼 관리</small></span></div>
      <nav aria-label="마스터 메뉴" className="sidebar-nav"><div className="nav-group"><p>운영 관리</p>{menu.map(([url,name,I])=><NavLink className={({isActive})=>'nav-item '+(isActive?'active':'')} key={url} to={url} title={name}><I size={18}/><span>{name}</span></NavLink>)}</div></nav>
      <div className="sidebar-bottom"><Link to="/master/profile" className="sidebar-help"><KeyRound size={17}/>내 계정</Link><button className="sidebar-help" onClick={leave}><LogOut size={17}/>로그아웃</button></div></div></aside>
    <div className="app-main"><header className="topbar"><div className="topbar-left"><Link to="/master/dashboard" className="mobile-header-brand" aria-label="FeedBridge"><Brand compact/></Link><span className="breadcrumb-parent">마스터 운영실</span><ChevronRight size={14}/><b>{title}</b></div><div className="topbar-right"><Link to="/master/profile" className="profile-button"><span className="user-avatar">{user.name.slice(0,1)}</span><b>{user.name}</b></Link><button className="icon-button" aria-label="로그아웃" onClick={leave}><LogOut size={17}/></button></div></header>
    <main id="master-main" className="page-content">{error&&<div role="alert" className="inline-alert danger">{error}<button onClick={()=>{setError('');refresh();}}>다시 시도</button></div>}{directory?<MasterContext.Provider value={{...directory,setDirectory:applyDirectory,refresh}}><Outlet/></MasterContext.Provider>:<p>사업자 현황을 불러오는 중…</p>}</main><footer className="app-footer">© 2026 FeedBridge</footer></div><nav className="mobile-bottom-nav" aria-label="관리자 모바일 메뉴">{menu.map(([url,name,ItemIcon])=><NavLink key={url} to={url}><ItemIcon size={20}/><span>{name}</span></NavLink>)}</nav></div>;
}
