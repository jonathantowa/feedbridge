/*
 * 날짜별 소비량 집계 rows를 SVG 선 그래프로 표시한다.
 * 전달 파라미터: rows는 날짜와 합계 소비량을 가진 배열이다.
 */
export default function ConsumptionChart({rows}) {
    const max = Math.max(1, ...rows.map(row => row.total));
    const points = rows.map((row, i) => [55 + i * 600 / Math.max(1, rows.length - 1), 215 - row.total / max * 175]);
    const line = points.map(point => point.join(',')).join(' ');
    return <div className="consumption-chart"><svg viewBox="0 0 690 260" role="img" aria-label="최근 14일 날짜별 소비량 추이">
        {[0, 1, 2, 3, 4].map(i => <g key={i}><line x1="55" x2="655" y1={215-i*43.75} y2={215-i*43.75} stroke="#e5ebe7"/><text x="47" y={219-i*43.75} textAnchor="end">{Math.round(max*i/4).toLocaleString()}</text></g>)}
        <text x="12" y="20">kg</text>
        <polygon points={`55,215 ${line} 655,215`} fill="#79a88d" opacity="0.15"/>
        <polyline points={line} fill="none" stroke="#175f63" strokeWidth="3" strokeLinejoin="round"/>
        {points.map(([x,y],i) => <g key={rows[i].date}><circle cx={x} cy={y} r="4" fill="#175f63"><title>{rows[i].date}: {rows[i].total.toLocaleString()} kg</title></circle>{(i%3===0 || i===rows.length-1)&&<text x={x} y="242" textAnchor="middle">{rows[i].date.slice(5)}</text>}</g>)}
    </svg>{rows.every(row=>row.total===0)&&<p className="chart-empty">해당 기간 소비 기록이 없습니다.</p>}</div>;
}
