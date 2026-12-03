from pathlib import Path
import json
import oracledb
from dotenv import dotenv_values
env=dotenv_values(Path(__file__).resolve().parents[1]/'ai'/'.env')
with oracledb.connect(user=env['ORACLE_USER'],password=env['ORACLE_PASSWORD'],dsn=env['ORACLE_DSN']) as conn:
 c=conn.cursor()
 for name,sql in [('suppliers','select * from suppliers where business_id=1 order by supplier_id'),('links','select supplier_id,count(*) from supplier_products group by supplier_id order by supplier_id'),('constraints',"select constraint_name,delete_rule,status from user_constraints where table_name='SUPPLIER_PRODUCTS' and constraint_type='R'")]:
  c.execute(sql);print(name,json.dumps(c.fetchall(),default=str,ensure_ascii=False))
 try:
  c.execute("select supplier_id,business_id,supplier_name,contact_number,address,is_active,created_at,updated_at from suppliers as of timestamp (systimestamp - interval '30' minute) where supplier_name=:n",n='대구 공급사 01-1');print('flashback',json.dumps(c.fetchall(),default=str,ensure_ascii=False))
 except Exception as e:print('flashback_error',str(e))
