import {api} from './commonApi.js';
/*
 * 상품 조회 API 응답을 공통 화면 형식으로 변환한다.
 * 입력: ProductDTO의 productId, productCode, productName | 출력: 화면 공통 id, code, name
 * DTO 클래스명 변경은 JSON 필드명이 유지되는 한 이 변환에 영향을 주지 않는다.
 */

// 백엔드 camelCase 응답을 목록·상세 컴포넌트가 사용하는 공통 키로 보완한다.
const toProduct = row => ({
  ...row,
  id: String(row.productId),
  productId: String(row.productId),
  code: row.productCode,
  name: row.productName,
  // DB 코드값은 상품 조회 시 화면용 사육 단계 이름으로 변환한다.
  feedingStage: ({GROWING:'육성기',EARLY_FATTENING:'비육전기',LATE_FATTENING:'비육후기','육성':'육성기','비육 전기':'비육전기','비육 후기':'비육후기'})[row.feedingStage] || row.feedingStage
});

export async function getProducts() {
  return (await api('/products')).map(toProduct);
}

export async function getProduct(id) {
  // 현재 백엔드는 단건 API가 없어 전체 목록에서 URL productId와 일치하는 항목을 찾는다.
  const products = await getProducts();
  return products.find(product => product.id === String(id)) || null;
}
