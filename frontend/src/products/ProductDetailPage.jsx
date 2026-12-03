import {useEffect, useState} from 'react';
import {useParams} from 'react-router';
import PageHeader from '../common/components/PageHeader.jsx';
import StatusBadge from '../common/components/StatusBadge.jsx';
import {getProduct} from '../api/productApi.js';
/* URL productId를 받아 productApi의 조회 결과 중 일치하는 상품을 상세 표시한다. */

export default function ProductDetailPage() {
  const {productId} = useParams(), [product, setProduct] = useState(null), [error, setError] = useState('');
  // useParams()의 productId가 바뀌면 해당 상품을 다시 조회한다.
  useEffect(() => { getProduct(productId).then(setProduct).catch(e => setError(e.message)); }, [productId]);
  if (error) return <div className="inline-alert danger">{error}</div>;
  if (!product) return <div className="page-loading">상품 정보를 불러오는 중…</div>;
  return <><PageHeader eyebrow="PRODUCTS / DETAIL" title={product.name} description="상품 상세 정보를 확인합니다." back="/products"/><section className="panel"><dl className="detail-grid"><div><dt>상품명</dt><dd>{product.name}</dd></div><div><dt>상품 코드</dt><dd>{product.code || '—'}</dd></div><div><dt>상품 ID</dt><dd>{product.id}</dd></div><div><dt>운영 상태</dt><dd><StatusBadge value={product.isActive === 'Y' ? '활성' : '비활성'} /></dd></div></dl><div className="inline-alert warning mt-4">상품 등록·수정·삭제 API가 아직 백엔드에 구현되지 않았습니다.</div></section></>;
}
