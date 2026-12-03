import PageHeader from './PageHeader.jsx';
import EmptyState from './EmptyState.jsx';

export default function FeatureUnavailable({title, eyebrow='FEATURE', description}) {
  return <><PageHeader eyebrow={eyebrow} title={title} description={description}/><section className="panel"><EmptyState title="아직 구현되지 않은 기능입니다" description="백엔드 API와 업무 규칙이 구현되면 이 화면에 연결됩니다."/></section></>;
}
