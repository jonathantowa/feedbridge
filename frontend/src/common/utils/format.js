export const number = (value, digits=0) => Number(value || 0).toLocaleString('ko-KR',{maximumFractionDigits:digits});
export const kg = (value) => `${number(value)} kg`;
export const ton = (value) => `${number(Number(value)/1000,1)} t`;
export const won = (value) => `${number(value)}원`;
export const dateLabel = (value) => value ? value.replaceAll('-','.') : '—';
export const sumItems = (items=[]) => items.reduce((n,i)=>n+Number(i.quantity||0),0);
export const totalPrice = (items=[]) => items.reduce((n,i)=>n+Number(i.quantity||0)*Number(i.unitPrice||0),0);
export const addDays = (date,days) => {const d=new Date(`${date}T00:00:00Z`); d.setUTCDate(d.getUTCDate()+days); return d.toISOString().slice(0,10);};
export const downloadCsv = (filename, headers, rows) => {
  const cell = v => {let s=String(v??''); if(/^[=+@\-]/.test(s)) s="'"+s; return '"'+s.replaceAll('"','""')+'"';};
  const blob=new Blob(['\uFEFF'+[headers,...rows].map(r=>r.map(cell).join(',')).join('\r\n')],{type:'text/csv;charset=utf-8;'});
  const url=URL.createObjectURL(blob); const a=document.createElement('a'); a.href=url; a.download=filename; a.click(); setTimeout(()=>URL.revokeObjectURL(url),1000);
};
