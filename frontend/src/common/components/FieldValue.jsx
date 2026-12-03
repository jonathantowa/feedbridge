import {valueFormatters} from '../utils/valueFormatters.js';
import {Link} from 'react-router';
import StatusBadge from './StatusBadge.jsx';
import {number,kg,won,dateLabel,sumItems,totalPrice} from '../utils/format.js';
export function plainValue(row,col,data){const v=row[col.key];if(valueFormatters[col.type])return valueFormatters[col.type](row,col,data);if(col.type==='ref')return v||'—';if(col.type==='items')return kg(sumItems(row.items));if(col.type==='amount')return won(totalPrice(row.items));if(col.type==='kg')return kg(v);if(col.type==='money')return won(v);if(col.type==='number')return number(v);if(col.type==='days')return `${v}일`;if(col.type==='date')return dateLabel(v);if(col.type==='signed')return `${v>0?'+':''}${kg(v)}`;return v||'—';}
export default function FieldValue({row,column}){if(column.type==='status')return <StatusBadge value={row[column.key]}/>;const value=plainValue(row,column,{});return <span className={['kg','number','money','amount','signed'].includes(column.type)?'numeric':''}>{value}</span>;}
