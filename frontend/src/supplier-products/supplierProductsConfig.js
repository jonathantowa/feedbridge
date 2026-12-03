import {f,ref,select,num,columns,common} from "../common/utils/formSchema.js";
/*
 * 공급업체별 상품 목록의 제목·설명·컬럼·필터 구성을 정의하는 화면 설정 파일이다.
 */



export const supplierProductsConfig={...common,key:'supplierProducts',base:'/supplier-products',param:'supplierProductId',singular:'공급 상품',title:'공급업체별 공급 상품',english:'SUPPLIER PRODUCTS',description:'공급업체와 상품의 연결 및 상품별 납품 소요일을 관리합니다.',icon:'PackageCheck',prefix:'SP',fields:[ref('supplierId','공급업체','suppliers'),ref('productId','상품','products'),num('leadTimeDays','납품 소요일 (일)',0),select('isActive','연결 상태',['Y','N'])],columns:columns(['supplierId','공급업체','ref'],['productId','상품','ref'],['leadTimeDays','납품 소요일','days'],['isActive','연결 상태','status']),filters:['productId','isActive']};

supplierProductsConfig.prefillFields=['productId'];
supplierProductsConfig.fields=supplierProductsConfig.fields.map(f=>({...f,displayType:f.type==='number'?(f.name==='price'?'money':['quantity','minStock','onHand','dailyConsumption'].includes(f.name)?'kg':'number'):f.name==='status'?'status':f.type}));
supplierProductsConfig.detailLinks=()=>[];

supplierProductsConfig.summaryTone=label=>['긴급','취소'].includes(label)?'red':'';
