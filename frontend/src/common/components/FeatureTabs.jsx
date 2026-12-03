import {NavLink} from 'react-router';
import {navigation} from '../utils/navigationRegistry.js';
export default function FeatureTabs({group,items=navigation.tabs[group]||[]}){return <nav className="feature-tabs" aria-label="하위 업무 메뉴">{items.map(([to,label])=><NavLink to={to} key={to} end={true} className={({isActive})=>isActive?'active':''}>{label}</NavLink>)}</nav>;}
