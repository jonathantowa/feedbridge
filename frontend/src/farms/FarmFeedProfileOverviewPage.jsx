import {useEffect, useMemo, useState} from 'react';
/*
 * 전체 농가 기준 사료 보유량 요약 화면이다.
 * API에서 받은 농가·보유량 데이터를 농가별 상품 수와 총 보유량으로 집계한다.
 */
import {Link} from 'react-router';
import PageHeader from '../common/components/PageHeader.jsx';
import {getFarmOverviewData} from '../api/farmOverviewApi.js';
import OverviewSummary from './OverviewSummary.jsx';

export default function FarmFeedProfileOverviewPage() {
    const [data, setData] = useState(null), [farmId, setFarmId] = useState(''), [error, setError] = useState('');
    useEffect(() => {
        getFarmOverviewData().then(setData).catch(e => setError(e.message));
    }, []);
    const rows = useMemo(() => {
        if (!data) return [];
        const map = new Map(data.farms.map(f => [f.id, {farm: f, total: 0, count: 0}]));
        data.profiles.forEach(p => {
            const row = map.get(String(p.farmId));
            if (row) {
                row.total += Number(p.reportedStockKg || 0);
                row.count++
            }
        });
        return [...map.values()].filter(r => !farmId || r.farm.id === farmId).sort((a, b) => b.total - a.total)
    }, [data, farmId]);
    return <><PageHeader eyebrow="FARMS / FEED PROFILES" title="농가별 사료 보유량"
                         description="전체 농가의 상품별 보고 잔량을 확인합니다."/>{error &&
        <p className="inline-alert danger">{error}</p>}{data && <OverviewSummary rows={rows}/>}{data && <section className="panel list-panel overview-table">
        <div className="feature-list-toolbar"><select className="form-select" value={farmId}
                                                      onChange={e => setFarmId(e.target.value)}>
            <option value="">전체 농가</option>
            {data.farms.map(f => <option key={f.id} value={f.id}>{f.name}</option>)}</select><span
            className="count-label">{rows.length}개 농가</span></div>
        <table className="table">
            <thead>
            <tr>
                <th>농가</th>
                <th>상품 수</th>
                <th>총 보유량</th>
                <th>상세</th>
            </tr>
            </thead>
            <tbody>{rows.map(r => <tr key={r.farm.id}>
                <td>{r.farm.name}</td>
                <td>{r.count}종</td>
                <td>{r.total.toLocaleString()} kg</td>
                <td><Link to={`/farms/${r.farm.id}/feed-profiles`}>확인</Link></td>
            </tr>)}</tbody>
        </table>
    </section>}</>
}
