import {f,select,num,name,columns,common} from "../common/utils/formSchema.js";
/* 농가 화면의 입력 키, 목록 열, URL 파라미터와 상세 하위 링크를 선언하는 화면 설정이다. */

export const farmsConfig={...common,key:'farms',base:'/farms',param:'farmId',singular:'농가',title:'농가 관리',english:'FARMS',description:'농가 기본 정보와 납품 소요일을 관리합니다.',icon:'House',prefix:'FRM',
    fields:[{...name,label:'농가명'},f('phone','연락처','tel',{required:false}),f('address','주소','text',{required:false,wide:true,maxLength:255}),num('deliveryLeadDays','납품 소요일 (일)',0),{...select('isActive','운영 상태',['Y','N']),hideCreate:true}],
    columns:columns(['name','농가명'],['phone','연락처'],['address','주소'],['deliveryLeadDays','납품 소요일','days'],['isActive','운영 상태','status']),filters:['isActive']};

farmsConfig.prefillFields=['farmId','productId'];
farmsConfig.fields=farmsConfig.fields.map(f=>({...f,displayType:f.type==='number'?(f.name==='price'?'money':['quantity','minStock','onHand','dailyConsumption'].includes(f.name)?'kg':'number'):f.name==='status'?'status':f.type}));
// 선택 농가 record.id를 하위 보유량·소비량 URL의 farmId로 전달한다.
farmsConfig.detailLinks=record=>[{to:`/farms/${record.id}/feed-profiles`,icon:'Package',label:'사료 보유량'},{to:`/farms/${record.id}/consumptions`,icon:'ChartNoAxesCombined',label:'일일 소비량'}];

farmsConfig.summaryTone=label=>['긴급','취소'].includes(label)?'red':'';
