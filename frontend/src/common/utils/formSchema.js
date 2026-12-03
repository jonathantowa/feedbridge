export const f=(name,label,type='text',extra={})=>({name,label,type,required:true,...extra});
export const ref=(name,label,source,extra={})=>f(name,label,'ref',{source,...extra});
export const select=(name,label,options,extra={})=>f(name,label,'select',{options,...extra});
export const num=(name,label,min=0,extra={})=>f(name,label,'number',{min,...extra});
export const memo=f('memo','메모','textarea',{required:false,wide:true,maxLength:500});
export const name=f('name','이름','text',{maxLength:100});
export const columns=(...pairs)=>pairs.map(([key,label,type])=>({key,label,type}));
export const common={pageSize:8};
