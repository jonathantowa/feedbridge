import {f,select,name,columns,common} from "../common/utils/formSchema.js";
/* 공급업체 화면의 입력 키, 목록 열, URL 파라미터를 선언하는 화면 설정이다. */

export const suppliersConfig={...common,key:'suppliers',base:'/suppliers',param:'supplierId',singular:'공급업체',title:'공급업체 관리',english:'SUPPLIERS',description:'공급업체 기본 정보와 운영 상태를 관리합니다.',icon:'Factory',prefix:'SUP',fields:[{...name,label:'공급업체명'},f('phone','연락처','tel',{required:false}),f('address','주소','text',{required:false,wide:true,maxLength:255}),{...select('isActive','운영 상태',['Y','N']),hideCreate:true}],columns:columns(['name','공급업체명'],['phone','연락처'],['address','주소'],['isActive','운영 상태','status']),filters:['isActive']};

suppliersConfig.prefillFields=['farmId','productId','orderId','purchaseId'];
suppliersConfig.fields=suppliersConfig.fields.map(f=>({...f,displayType:f.type==='number'?(f.name==='price'?'money':['quantity','minStock','onHand','dailyConsumption'].includes(f.name)?'kg':'number'):f.name==='status'?'status':f.type}));
suppliersConfig.detailLinks=()=>[];

suppliersConfig.summaryTone=label=>['긴급','취소'].includes(label)?'red':'';
