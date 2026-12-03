import {Link} from 'react-router';
import Icon from './Icon.jsx';
export default function PageHeader({eyebrow,title,actions,back}){return <header className="page-heading"> <div>{back&&<Link className="back-link" to={back}><Icon name="ArrowLeft" size={15}/> 목록으로</Link>}<p className="eyebrow">{eyebrow}</p><h1>{title}</h1></div>{actions&&<div className="page-actions">{actions}</div>}</header>;}
