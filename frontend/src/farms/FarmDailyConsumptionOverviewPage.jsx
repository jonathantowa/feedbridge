import {useEffect, useMemo, useState} from 'react';
/*
 * 전체 농가 기준 일일 소비량 요약 화면이다.
 * API에서 받은 소비 기록을 농가별 기록 수와 누적 소비량으로 집계한다.
 */
import {Link} from 'react-router';
import PageHeader from '../common/components/PageHeader.jsx';
import {getFarmOverviewData} from '../api/farmOverviewApi.js';
import OverviewSummary from './OverviewSummary.jsx';

export default function FarmDailyConsumptionOverviewPage() {
    const [data, setData] = useState(null), [farmId, setFarmId] = useState(''), [error, setError] = useState('');
    useEffect(() => {
        getFarmOverviewData().then(setData).catch(e => setError(e.message));
    }, []);
    const rows = useMemo(() => {
        if (!data) return [];
        const map = new Map(data.farms.map(f => [f.id, {farm: f, total: 0, count: 0}]));
        data.consumptions.forEach(c => {
            const row = map.get(String(c.farmId));
            if (row) {
                row.total += Number(c.consumedKg || 0);
                row.count++
            }
        });
        return [...map.values()].filter(r => !farmId || r.farm.id === farmId).sort((a, b) => b.total - a.total)
    }, [data, farmId]);
    return <><PageHeader eyebrow="FARMS / CONSUMPTIONS" title="농가별 일일 소비량" description="전체 농가의 소비 기록을 확인합니다."/>{error &&
        <p className="inline-alert danger">{error}</p>}{data && <OverviewSummary rows={rows} consumption/>}{data && <section className="panel list-panel overview-table">
        <div className="feature-list-toolbar"><select className="form-select" value={farmId}
                                                      onChange={e => setFarmId(e.target.value)}>
            <option value="">전체 농가</option>
            {data.farms.map(f => <option key={f.id} value={f.id}>{f.name}</option>)}</select><span
            className="count-label">{rows.reduce((sum, r) => sum + r.count, 0)}건</span></div>
        <table className="table">
            <thead>
            <tr>
                <th>농가</th>
                <th>기록 수</th>
                <th>누적 소비량</th>
                <th>상세</th>
            </tr>
            </thead>
            <tbody>{rows.map(r => <tr key={r.farm.id}>
                <td>{r.farm.name}</td>
                <td>{r.count}건</td>
                <td>{r.total.toLocaleString()} kg</td>
                <td><Link to={`/farms/${r.farm.id}/consumptions`}>확인</Link></td>
            </tr>)}</tbody>
        </table>
    </section>}</>
}
