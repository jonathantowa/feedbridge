import {useEffect, useState} from 'react';
/*
 * 농가 기본 정보·사료 보유량·일일 소비량 하위 화면이 공유하는 레이아웃이다.
 * 수신 위치: useParams()의 farmId로 농가명·주소·연락처를 조회해 상단에 표시한다.
 */
import {NavLink, useParams} from 'react-router';
import PageHeader from '../common/components/PageHeader.jsx';
import {getFarm} from '../api/farmApi.js';

export default function FarmSubPageLayout({eyebrow, title, description, children, actions, back='/farms'}) {
  const {farmId} = useParams();
  const [farm, setFarm] = useState(null), [error, setError] = useState('');
  useEffect(() => {
    let active = true;
    setFarm(null);
    setError('');
    getFarm(farmId).then(value => { if (active) setFarm(value); })
      .catch(e => { if (active) setError(e.message); });
    return () => { active = false; };
  }, [farmId]);
  if (error) return <div className="inline-alert danger">{error}</div>;
  if (!farm) return <div className="page-loading">농가 정보를 불러오는 중…</div>;
  return <div className="farm-subpage"><PageHeader eyebrow={eyebrow} title={title} description={description} back={back} actions={actions}/>
    <section className="farm-context-card" aria-label="선택한 농가 정보">
      <div><span className="farm-context-label">현재 농가</span><h2>{farm.name}</h2></div>
      <dl><div><dt>주소</dt><dd>{farm.address || '주소 미등록'}</dd></div><div><dt>전화번호</dt><dd>{farm.phone ? <a href={`tel:${farm.phone}`}>{farm.phone}</a> : '전화번호 미등록'}</dd></div></dl>
    </section>
    <nav className="farm-subpage-tabs" aria-label="농가 관리 탭"><NavLink end to={`/farms/${farmId}`}>기본 정보</NavLink><NavLink to={`/farms/${farmId}/feed-profiles`}>사료 보유량</NavLink><NavLink to={`/farms/${farmId}/consumptions`}>일일 소비량</NavLink></nav>{children}</div>;
}
