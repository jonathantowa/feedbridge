import {useState} from 'react';
const stageOf=p=>{const v=(p?.feedingStage||p?.name||'').replaceAll(' ','');return /LATE_FATTENING|비육후/.test(v)?'비육후기':/EARLY_FATTENING|비육전/.test(v)?'비육전기':/GROWING|육성/.test(v)?'육성기':''};
const feedOf=p=>/사일/.test(p?.name||'')?'옥수수 사일리지':/배합/.test(p?.name||'')?'배합사료':/볏짚/.test(p?.name||'')?'볏짚':'';
/* 사업자 범위로 전달받은 상품 중 버튼 조합이 유일한 경우에만 productId를 반환한다. */
export default function FeedProductChoice({products,value,onChange,disabled=false}){
 const selected=products.find(p=>String(p.id)===String(value));
 const [stage,setStage]=useState(''),[feed,setFeed]=useState('');
 const currentStage=stage||stageOf(selected),currentFeed=feed||feedOf(selected);
 function choose(s,f){setStage(s);setFeed(f);const matches=products.filter(p=>stageOf(p)===s&&feedOf(p)===f);onChange(matches.length===1?matches[0].id:'')}
 return <div className="feed-field-wide"><fieldset className="choice-field"><legend>사육 단계</legend><div className="choice-buttons">{['육성기','비육전기','비육후기'].map(s=><button key={s} type="button" disabled={disabled} aria-pressed={currentStage===s} onClick={()=>choose(s,currentFeed)}>{s}</button>)}</div></fieldset><fieldset className="choice-field"><legend>사료 종류</legend><div className="choice-buttons">{['옥수수 사일리지','배합사료','볏짚'].map(f=><button key={f} type="button" disabled={disabled} aria-pressed={currentFeed===f} onClick={()=>choose(currentStage,f)}>{f}</button>)}</div></fieldset><p className="product-match" role="status">{selected?selected.name:currentStage&&currentFeed?'해당 조합의 상품을 하나로 확인할 수 없습니다.':'사육 단계와 사료 종류를 선택해 주세요.'}{disabled&&selected?' · 등록된 상품은 변경할 수 없습니다.':''}</p></div>
}
