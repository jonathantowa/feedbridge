-- FeedBridge H2 development data: 3 businesses, admin and biz001..biz003.
-- Product types are limited to 볏짚, 배합사료, 옥수수 사일리지.
-- Each business owns the same 3 product types for tenant-scope testing.
-- Login passwords are documented in test-account.txt; the DB stores PBKDF2 hashes only.

-- businesses: 3 records
INSERT INTO businesses (business_number, business_name, contact_number, address, is_active, created_at) VALUES ('1000000001', '피드브릿지 대구유통 01호', '053-100-0001', '대구 사료유통로 1', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO businesses (business_number, business_name, contact_number, address, is_active, created_at) VALUES ('1000000002', '피드브릿지 경북유통 02호', '053-100-0002', '경북 사료유통로 2', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO businesses (business_number, business_name, contact_number, address, is_active, created_at) VALUES ('1000000003', '피드브릿지 경남유통 03호', '053-100-0003', '경남 사료유통로 3', 'Y', TIMESTAMP '2026-10-10 09:00:00');

-- accounts: 4 records
INSERT INTO accounts (business_id, login_id, password_hash, role, is_active, created_at) VALUES (NULL, 'admin', 'd1170af6a580358a210fcddebb3c6fe985579f0ec3860c6aaf28e28e7eb67cec4908e4f178c48baff55dcd59e63b6992', 'MASTER', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO accounts (business_id, login_id, password_hash, role, is_active, created_at) VALUES (1, 'biz001', 'c3944463f4620c7ccbfb23814c690c9b25615e23c8b69768fd00c779735f5b4a19cc545c62703fb5e09c4e5cf971e02c', 'BUSINESS', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO accounts (business_id, login_id, password_hash, role, is_active, created_at) VALUES (2, 'biz002', '027f69149e2e8de4a0fb91241e62f150dfaf56a486ecfa9844e0974457487d192c67287dd959049d7bfb1dc66405892d', 'BUSINESS', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO accounts (business_id, login_id, password_hash, role, is_active, created_at) VALUES (3, 'biz003', '7f582763e4ceb8e5e06faa7ac044bc5d7f5b3fad23ca0b5f121c3bb36471d2636e70de8cc3509bfead4e93f36c6a8656', 'BUSINESS', 'Y', TIMESTAMP '2026-10-10 09:00:00');

-- products: 9 records
INSERT INTO products (business_id, product_code, product_name, livestock_type, feeding_stage, package_weight_kg, safety_stock_kg, supply_status, supply_block_reason, supply_status_changed_at, is_active, created_at) VALUES (1, 'FEED-001', '볏짚', '한우', '육성', 20.00, 350, 'AVAILABLE', NULL, TIMESTAMP '2026-11-22 09:00:00', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO products (business_id, product_code, product_name, livestock_type, feeding_stage, package_weight_kg, safety_stock_kg, supply_status, supply_block_reason, supply_status_changed_at, is_active, created_at) VALUES (1, 'FEED-002', '배합사료', '한우', '육성', 20.00, 400, 'AVAILABLE', NULL, TIMESTAMP '2026-11-22 09:00:00', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO products (business_id, product_code, product_name, livestock_type, feeding_stage, package_weight_kg, safety_stock_kg, supply_status, supply_block_reason, supply_status_changed_at, is_active, created_at) VALUES (1, 'FEED-003', '옥수수 사일리지', '양돈', '성장', 20.00, 450, 'BLOCKED', '제조사 공급 점검', TIMESTAMP '2026-11-22 09:00:00', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO products (business_id, product_code, product_name, livestock_type, feeding_stage, package_weight_kg, safety_stock_kg, supply_status, supply_block_reason, supply_status_changed_at, is_active, created_at) VALUES (2, 'FEED-001', '볏짚', '한우', '육성', 20.00, 350, 'AVAILABLE', NULL, TIMESTAMP '2026-11-22 09:00:00', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO products (business_id, product_code, product_name, livestock_type, feeding_stage, package_weight_kg, safety_stock_kg, supply_status, supply_block_reason, supply_status_changed_at, is_active, created_at) VALUES (2, 'FEED-002', '배합사료', '한우', '육성', 20.00, 400, 'AVAILABLE', NULL, TIMESTAMP '2026-11-22 09:00:00', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO products (business_id, product_code, product_name, livestock_type, feeding_stage, package_weight_kg, safety_stock_kg, supply_status, supply_block_reason, supply_status_changed_at, is_active, created_at) VALUES (2, 'FEED-003', '옥수수 사일리지', '양돈', '성장', 20.00, 450, 'BLOCKED', '제조사 공급 점검', TIMESTAMP '2026-11-22 09:00:00', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO products (business_id, product_code, product_name, livestock_type, feeding_stage, package_weight_kg, safety_stock_kg, supply_status, supply_block_reason, supply_status_changed_at, is_active, created_at) VALUES (3, 'FEED-001', '볏짚', '한우', '육성', 20.00, 350, 'AVAILABLE', NULL, TIMESTAMP '2026-11-22 09:00:00', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO products (business_id, product_code, product_name, livestock_type, feeding_stage, package_weight_kg, safety_stock_kg, supply_status, supply_block_reason, supply_status_changed_at, is_active, created_at) VALUES (3, 'FEED-002', '배합사료', '한우', '육성', 20.00, 400, 'AVAILABLE', NULL, TIMESTAMP '2026-11-22 09:00:00', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO products (business_id, product_code, product_name, livestock_type, feeding_stage, package_weight_kg, safety_stock_kg, supply_status, supply_block_reason, supply_status_changed_at, is_active, created_at) VALUES (3, 'FEED-003', '옥수수 사일리지', '양돈', '성장', 20.00, 450, 'BLOCKED', '제조사 공급 점검', TIMESTAMP '2026-11-22 09:00:00', 'Y', TIMESTAMP '2026-10-10 09:00:00');

-- farms: 30 records (10 per business)
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (1, '대구 시연농가 01-1', '010-0001-0001', '대구 축산로 11', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (1, '대구 시연농가 01-2', '010-0001-0002', '대구 축산로 12', 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (1, '대구 시연농가 01-3', '010-0001-0003', '대구 축산로 13', 4, 'N', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (1, '대구 시연농가 01-4', '010-0001-0004', '대구 축산로 14', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (1, '대구 시연농가 01-5', '010-0001-0005', '대구 축산로 15', 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (1, '대구 시연농가 01-6', '010-0001-0006', '대구 축산로 16', 4, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (1, '대구 시연농가 01-7', '010-0001-0007', '대구 축산로 17', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (1, '대구 시연농가 01-8', '010-0001-0008', '대구 축산로 18', 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (1, '대구 시연농가 01-9', '010-0001-0009', '대구 축산로 19', 4, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (1, '대구 시연농가 01-10', '010-0001-0010', '대구 축산로 20', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (2, '경북 시연농가 02-1', '010-0002-0001', '경북 축산로 21', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (2, '경북 시연농가 02-2', '010-0002-0002', '경북 축산로 22', 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (2, '경북 시연농가 02-3', '010-0002-0003', '경북 축산로 23', 4, 'N', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (2, '경북 시연농가 02-4', '010-0002-0004', '경북 축산로 24', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (2, '경북 시연농가 02-5', '010-0002-0005', '경북 축산로 25', 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (2, '경북 시연농가 02-6', '010-0002-0006', '경북 축산로 26', 4, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (2, '경북 시연농가 02-7', '010-0002-0007', '경북 축산로 27', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (2, '경북 시연농가 02-8', '010-0002-0008', '경북 축산로 28', 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (2, '경북 시연농가 02-9', '010-0002-0009', '경북 축산로 29', 4, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (2, '경북 시연농가 02-10', '010-0002-0010', '경북 축산로 30', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (3, '경남 시연농가 03-1', '010-0003-0001', '경남 축산로 31', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (3, '경남 시연농가 03-2', '010-0003-0002', '경남 축산로 32', 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (3, '경남 시연농가 03-3', '010-0003-0003', '경남 축산로 33', 4, 'N', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (3, '경남 시연농가 03-4', '010-0003-0004', '경남 축산로 34', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (3, '경남 시연농가 03-5', '010-0003-0005', '경남 축산로 35', 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (3, '경남 시연농가 03-6', '010-0003-0006', '경남 축산로 36', 4, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (3, '경남 시연농가 03-7', '010-0003-0007', '경남 축산로 37', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (3, '경남 시연농가 03-8', '010-0003-0008', '경남 축산로 38', 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (3, '경남 시연농가 03-9', '010-0003-0009', '경남 축산로 39', 4, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO farms (business_id, farm_name, contact_number, address, delivery_lead_days, is_active, created_at) VALUES (3, '경남 시연농가 03-10', '010-0003-0010', '경남 축산로 40', 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');

-- suppliers: 6 records
INSERT INTO suppliers (business_id, supplier_name, contact_number, address, is_active, created_at) VALUES (1, '대구 공급사 01-1', '054-001-0001', '대구 공장로 11', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO suppliers (business_id, supplier_name, contact_number, address, is_active, created_at) VALUES (1, '대구 공급사 01-2', '054-001-0002', '대구 공장로 12', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO suppliers (business_id, supplier_name, contact_number, address, is_active, created_at) VALUES (2, '경북 공급사 02-1', '054-002-0001', '경북 공장로 21', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO suppliers (business_id, supplier_name, contact_number, address, is_active, created_at) VALUES (2, '경북 공급사 02-2', '054-002-0002', '경북 공장로 22', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO suppliers (business_id, supplier_name, contact_number, address, is_active, created_at) VALUES (3, '경남 공급사 03-1', '054-003-0001', '경남 공장로 31', 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO suppliers (business_id, supplier_name, contact_number, address, is_active, created_at) VALUES (3, '경남 공급사 03-2', '054-003-0002', '경남 공장로 32', 'Y', TIMESTAMP '2026-10-10 09:00:00');

-- supplier_products: 9 records
INSERT INTO supplier_products (supplier_id, product_id, lead_time_days, is_active, created_at) VALUES (1, 1, 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO supplier_products (supplier_id, product_id, lead_time_days, is_active, created_at) VALUES (1, 2, 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO supplier_products (supplier_id, product_id, lead_time_days, is_active, created_at) VALUES (1, 3, 4, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO supplier_products (supplier_id, product_id, lead_time_days, is_active, created_at) VALUES (3, 4, 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO supplier_products (supplier_id, product_id, lead_time_days, is_active, created_at) VALUES (3, 5, 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO supplier_products (supplier_id, product_id, lead_time_days, is_active, created_at) VALUES (3, 6, 4, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO supplier_products (supplier_id, product_id, lead_time_days, is_active, created_at) VALUES (5, 7, 2, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO supplier_products (supplier_id, product_id, lead_time_days, is_active, created_at) VALUES (5, 8, 3, 'Y', TIMESTAMP '2026-10-10 09:00:00');
INSERT INTO supplier_products (supplier_id, product_id, lead_time_days, is_active, created_at) VALUES (5, 9, 4, 'Y', TIMESTAMP '2026-10-10 09:00:00');
