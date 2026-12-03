/* 농가별 보유량 또는 소비량 집계 rows를 요약 수치와 비교 막대로 표시하는 표현 컴포넌트이다. */
export default function OverviewSummary({rows, consumption = false}) {
    const total = rows.reduce((sum,row)=>sum+row.total,0);
    const max = Math.max(1,...rows.map(row=>row.total));
    return <><div className="overview-metrics">{[['조회 농가',`${rows.length}개소`],['기록 보유 농가',`${rows.filter(row=>row.count>0).length}개소`],[consumption?'전체 기록 누적 소비량':'총 보고 보유량',`${total.toLocaleString()} kg`]].map(([label,value])=><article key={label}><span>{label}</span><strong>{value}</strong></article>)}</div><section className="overview-comparison"><h2>농가별 {consumption?'누적 소비량':'보유량'} 비교 <small>kg 기준</small></h2><div className="overview-bars">{rows.map(row=><div key={row.farm.id}><span>{row.farm.name}</span><div><i style={{width:`${row.total/max*100}%`}}/></div><b>{row.total.toLocaleString()}</b></div>)}</div></section></>;
}
