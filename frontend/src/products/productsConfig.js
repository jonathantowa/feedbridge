import {f,select,num,name,columns,common} from "../common/utils/formSchema.js";
/* 상품 화면의 표시 필드·열 정의다. 현재 상품 등록·수정 API는 없어 목록·상세 표시 기준으로 사용한다. */

export const productsConfig={...common,key:'products',base:'/products',param:'productId',singular:'상품',title:'상품 관리',english:'PRODUCTS',description:'상품 분류와 포장, 안전재고, 공급 상태를 관리합니다.',icon:'Package',prefix:'PRD',
    fields:[{...name,label:'상품명'},f('code','상품 코드','text',{maxLength:30,pattern:'[A-Za-z0-9-]+'}),select('livestockType','축종',['한우','돼지','닭','오리']),f('feedingStage','사육 단계','text',{maxLength:30}),num('packageWeightKg','포장 중량 (kg)',0.01,{step:0.01}),num('safetyStockKg','안전재고 (kg)',0,{step:0.01}),select('supplyStatus','공급 상태',['AVAILABLE','BLOCKED']),f('supplyBlockReason','차단 사유','textarea',{required:false,wide:true,maxLength:255}),select('isActive','운영 상태',['Y','N'])],
    columns:columns(['name','상품명'],['code','상품 코드'],['livestockType','축종'],['feedingStage','사육 단계'],['packageWeightKg','포장 중량','kg'],['safetyStockKg','안전재고','kg'],['supplyStatus','공급 상태','status'],['isActive','운영 상태','status']),filters:['livestockType','supplyStatus','isActive']};

productsConfig.prefillFields=['productId'];
productsConfig.fields=productsConfig.fields.map(f=>({...f,displayType:f.type==='number'?(f.name==='price'?'money':['quantity','minStock','onHand','dailyConsumption'].includes(f.name)?'kg':'number'):f.name==='status'?'status':f.type}));
productsConfig.detailLinks=()=>[];

productsConfig.summaryTone=label=>['긴급','취소'].includes(label)?'red':'';
