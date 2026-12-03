export default function Brand({compact=false}) {
  return <span className={'fb-brand'+(compact?' compact':'')}>
    <span className="grain-mark" aria-hidden="true"/>
    <span>Feed<span className="brand-weight">Bridge</span></span>
  </span>;
}
