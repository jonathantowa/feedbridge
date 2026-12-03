"""Oracle 과거 조회의 원본 ID 및 공급상품 관계를 복원한다."""
from pathlib import Path
from datetime import datetime
import json
import oracledb
from dotenv import dotenv_values
root=Path(__file__).resolve().parents[1]
env=dotenv_values(root/'ai'/'.env')
with oracledb.connect(user=env['ORACLE_USER'],password=env['ORACLE_PASSWORD'],dsn=env['ORACLE_DSN']) as conn:
 c=conn.cursor()
 c.execute("select cast(systimestamp - interval '30' minute as timestamp) from dual")
 at,=c.fetchone()
 original={}
 for table,key in [('suppliers','supplier_id'),('supplier_products','supplier_id')]:
  c.execute(f'SELECT * FROM {table} AS OF TIMESTAMP :at WHERE {key}=1',at=at)
  columns=[x[0] for x in c.description];rows=c.fetchall()
  original[table]={'columns':columns,'rows':rows}
 assert len(original['suppliers']['rows'])==1
 assert original['suppliers']['rows'][0][2]=='대구 공급사 01-1'
 assert len(original['supplier_products']['rows'])>0
 snapshot=root/'ai'/'data'/'snapshots'/('supplier_recovery_'+datetime.now().strftime('%Y%m%d_%H%M%S')+'.json')
 snapshot.write_text(json.dumps(original,default=str,ensure_ascii=False,indent=2),encoding='utf-8')
 for table,pk in [('suppliers','supplier_id'),('supplier_products','supplier_product_id')]:
  item=original[table];columns=item['columns'];index=columns.index(pk.upper())
  for row in item['rows']:
   c.execute(f'SELECT COUNT(*) FROM {table} WHERE {pk}=:id',id=row[index])
   count,=c.fetchone()
   assert count==0, '기존 ID와 충돌하여 복원을 중단합니다.'
   binds=','.join(':'+str(i+1) for i in range(len(columns)))
   c.execute(f'INSERT INTO {table} ({",".join(columns)}) VALUES ({binds})',row)
 conn.commit()
 print(json.dumps({'recovered':{k:len(v['rows']) for k,v in original.items()},'backup':str(snapshot)},ensure_ascii=False))
