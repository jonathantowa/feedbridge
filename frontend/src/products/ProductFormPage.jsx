import PageHeader from '../common/components/PageHeader.jsx';
import EmptyState from '../common/components/EmptyState.jsx';
/* 상품 등록·수정 경로 화면이다. 현재 백엔드가 상품 조회만 제공하므로 입력값을 API로 전송하지 않는다. */

export default function ProductFormPage({mode='create'}) {
  return <><PageHeader eyebrow={`PRODUCTS / ${mode.toUpperCase()}`} title={`상품 ${mode === 'update' ? '수정' : '등록'}`} back="/products"/><section className="panel"><EmptyState title="상품 API가 아직 준비되지 않았습니다" description="현재 백엔드는 상품 조회만 제공하며 등록·수정 API는 연결되지 않았습니다." action="상품 목록으로" to="/products"/></section></>;
}
