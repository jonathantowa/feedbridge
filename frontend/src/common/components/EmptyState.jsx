import {Link} from 'react-router';
import Icon from './Icon.jsx';
export default function EmptyState({title='검색 결과가 없습니다',description='검색어나 필터를 바꿔 다시 확인해 주세요.',action,to,icon='Search'}){return <div className="empty-state"><span className="empty-icon"><Icon name={icon} size={28}/></span><h3>{title}</h3><p>{description}</p>{action&&<Link className="btn btn-primary" to={to}><Icon name="Plus"/>{action}</Link>}</div>;}
