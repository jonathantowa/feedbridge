import {NavLink,Link} from 'react-router';
import Icon from './Icon.jsx';
import Brand from './Brand.jsx';
import {useAccount} from '../hooks/useAccount.js';
import {navigation} from '../utils/navigationRegistry.js';
export const navGroups=navigation.groups;
export default function Sidebar({onNavigate,onHelp,mobile=false}){
  const {user}=useAccount();
  const badges={};
  return <div className="sidebar-inner"><Link to="/dashboard" className="mast-brand" onClick={onNavigate}><Brand/></Link>
    <div className="workspace-switch"><span className="workspace-avatar"><Icon name="Factory" size={19}/></span><span><strong>{user.businessName}</strong><small>사업자 워크스페이스</small></span></div>
    <nav className="sidebar-nav" aria-label={mobile?'모바일 업무 메뉴':'주 업무 메뉴'}>{navGroups.map(group=><div className="nav-group" key={group.label}><p>{group.label}</p>{group.items.map(([to,label,icon])=><NavLink key={to} to={to} title={label} onClick={onNavigate} className={({isActive})=>'nav-item '+(isActive?'active':'')}><Icon name={icon} size={18}/><span>{label}</span>{badges[to]>0&&<b className="nav-count">{badges[to]}</b>}</NavLink>)}</div>)}</nav>
    <div className="sidebar-bottom"><Link to="/profile" className="sidebar-help" aria-label="내 설정" title="내 설정" onClick={onNavigate}><Icon name="Settings2" size={17}/>내 계정</Link><button className="sidebar-help" aria-label="시연 안내" title="시연 안내" onClick={onHelp}><Icon name="HelpCircle" size={17}/><span>시연 안내</span></button></div></div>;
}

