"""biz001 시연 데이터만 백업 후 날짜 이동 및 알림 사례 구성. 기본 실행은 조회만 한다."""
import csv
import json
import sys
from datetime import datetime, timedelta, timezone
from pathlib import Path
from zoneinfo import ZoneInfo
import oracledb
from dotenv import dotenv_values

root = Path(__file__).resolve().parents[1]
env = dotenv_values(root / 'ai' / '.env')
with oracledb.connect(user=env['ORACLE_USER'], password=env['ORACLE_PASSWORD'], dsn=env['ORACLE_DSN']) as conn:
    cur = conn.cursor()
    cur.execute("SELECT business_id FROM accounts WHERE login_id=:login", login='biz001')
    business_id, = cur.fetchone()
    assert business_id is not None
    cur.execute("SELECT farm_id, farm_name FROM farms WHERE business_id=:b AND is_active='Y' ORDER BY farm_id", b=business_id)
    farms = cur.fetchall()
    print(json.dumps({'businessId':business_id,'farms':farms}, ensure_ascii=False))
    tables = {}
    for table in ('farm_feed_profiles','farm_daily_consumptions'):
        cur.execute(f'SELECT t.* FROM {table} t JOIN farms f ON f.farm_id=t.farm_id WHERE f.business_id=:b ORDER BY t.farm_id', b=business_id)
        tables[table] = ([c[0].lower() for c in cur.description], cur.fetchall())
    print(json.dumps({k:len(v[1]) for k,v in tables.items()}))
    if '--apply' not in sys.argv:
        sys.exit(0)
    backup = root / 'ai' / 'data' / 'snapshots' / ('dashboard_demo_' + datetime.now().strftime('%Y%m%d_%H%M%S'))
    backup.mkdir(parents=True)
    for table,(columns,rows) in tables.items():
        with (backup / (table+'.csv')).open('w',encoding='utf-8-sig',newline='') as f:
            writer=csv.writer(f);writer.writerow(columns);writer.writerows(rows)
    # 한국 로컬 날짜로 계산하며 DB TIMESTAMP에는 시간대 없는 로컬 시각을 저장한다.
    now = datetime.now(timezone(timedelta(hours=9))).replace(tzinfo=None, microsecond=0)
    cur.execute('SELECT MAX(c.usage_date) FROM farm_daily_consumptions c JOIN farms f ON f.farm_id=c.farm_id WHERE f.business_id=:b',b=business_id)
    latest, = cur.fetchone()
    assert latest, '소비 이력이 없습니다.'
    shift = (now.date()-latest.date()).days
    # 양수 이동 시 중복키 충돌을 피하도록 날짜 내림차순으로 갱신한다.
    columns, records = tables['farm_daily_consumptions']
    records = sorted(records,key=lambda r:r[columns.index('usage_date')],reverse=shift>0)
    for row in records:
        cur.execute('UPDATE farm_daily_consumptions SET usage_date=:d WHERE consumption_id=:i',d=row[columns.index('usage_date')]+timedelta(days=shift),i=row[columns.index('consumption_id')])
    active_ids=[f[0] for f in farms]
    for index,farm_id in enumerate(active_ids):
        days = [2,5,12,12][index%4]
        reported_at = now-timedelta(days=10) if index%4==3 else now-timedelta(hours=1)
        cur.execute('SELECT product_id,AVG(consumed_kg) FROM farm_daily_consumptions WHERE farm_id=:f AND usage_date>=:begin_date AND usage_date<=:finish GROUP BY product_id',f=farm_id,begin_date=datetime.combine(now.date()-timedelta(days=13),datetime.min.time()),finish=now)
        for product,average in cur.fetchall():
            cur.execute('UPDATE farm_feed_profiles SET reported_stock_kg=:stock,reported_at=:at WHERE farm_id=:f AND product_id=:p',stock=round(average*days,2),at=reported_at,f=farm_id,p=product)
    conn.commit()
    print(json.dumps({'backup':str(backup),'dateShiftDays':shift,'scenarioDays':[2,5,12],'staleDays':10},ensure_ascii=False))
    cur.execute('SELECT CASE WHEN p.reported_at<:cutoff THEN \'정보 확인\' WHEN p.reported_stock_kg/a.avg_kg<=3 THEN \'긴급\' WHEN p.reported_stock_kg/a.avg_kg<=7 THEN \'확인 필요\' ELSE \'양호\' END,COUNT(*) FROM farm_feed_profiles p JOIN farms f ON f.farm_id=p.farm_id JOIN (SELECT farm_id,product_id,AVG(consumed_kg) avg_kg FROM farm_daily_consumptions WHERE usage_date>=:begin_date AND usage_date<=:finish GROUP BY farm_id,product_id) a ON a.farm_id=p.farm_id AND a.product_id=p.product_id WHERE f.business_id=:b AND f.is_active=\'Y\' AND a.avg_kg>0 GROUP BY CASE WHEN p.reported_at<:cutoff THEN \'정보 확인\' WHEN p.reported_stock_kg/a.avg_kg<=3 THEN \'긴급\' WHEN p.reported_stock_kg/a.avg_kg<=7 THEN \'확인 필요\' ELSE \'양호\' END',cutoff=now-timedelta(days=7),begin_date=datetime.combine(now.date()-timedelta(days=13),datetime.min.time()),finish=now,b=business_id)
    print(json.dumps(cur.fetchall(),ensure_ascii=False))
