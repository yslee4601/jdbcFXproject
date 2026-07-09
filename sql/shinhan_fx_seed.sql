/* ============================================================
   신한은행 외환 미니뱅킹 - 데모 시드 데이터 (Oracle 11g XE)
   실행 순서: shinhan_fx_schema_oracle11g.sql 실행 후 이 파일 실행
   대상 계정: shinhan_fx_1
   주의: 스키마 스크립트가 이미 아래 기준데이터를 INSERT 함
        - CURRENCY(USD,JPY,EUR,CNY,GBP), COUNTRY(US,JP,CN),
          BANK(SHBKKRSE,CITIUS33), BRANCH(0001,0501)
        - CUSTOMER #1 홍길동(gildong), ACCOUNT #1(잔액 5,000,000),
          FX_DEPOSIT_PRODUCT #1 외화보통예금(USD)
   이 시드는 그 위에 화면 시연용 데이터를 추가한다. (1회 실행 가정)
   ============================================================ */

/* ---------- 1. 고객 연락처 (지정환율 SMS 통지용) ---------- */
INSERT INTO CUSTOMER_CONTACT (contact_id, customer_id, contact_type, contact_value, sms_yn)
     VALUES (SEQ_CONTACT.NEXTVAL, 1, 'MOBILE', '010-1234-5678', 'Y');
INSERT INTO CUSTOMER_CONTACT (contact_id, customer_id, contact_type, contact_value, sms_yn)
     VALUES (SEQ_CONTACT.NEXTVAL, 1, 'EMAIL', 'gildong@example.com', 'N');

/* ---------- 2. 환율 고시 회차 (2일치) ---------- */
INSERT INTO FX_RATE_ANNOUNCEMENT (announce_id, announce_date, round_no, announce_time)
     VALUES (SEQ_RATE_ANN.NEXTVAL, TO_DATE('2026-06-16','YYYY-MM-DD'), 1, '09:30:00');
INSERT INTO FX_RATE_ANNOUNCEMENT (announce_id, announce_date, round_no, announce_time)
     VALUES (SEQ_RATE_ANN.NEXTVAL, TO_DATE('2026-06-17','YYYY-MM-DD'), 1, '09:30:00');
INSERT INTO FX_RATE_ANNOUNCEMENT (announce_id, announce_date, round_no, announce_time)
     VALUES (SEQ_RATE_ANN.NEXTVAL, TO_DATE('2026-06-17','YYYY-MM-DD'), 2, '13:00:00');

/* ---------- 3. 회차별 통화 환율 ----------
   각 행: 매매기준율, 현찰사실때, 현찰파실때, 송금보낼때, 송금받을때
   announce_id 는 (announce_date, round_no) 로 안전하게 조회한다. */

/* 2026-06-16 1회차 */
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'USD', 1378.50, 1402.10, 1354.90, 1392.20, 1364.80
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-16','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'JPY', 878.40, 895.10, 861.70, 887.10, 869.70
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-16','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'EUR', 1488.20, 1517.80, 1458.60, 1503.10, 1473.30
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-16','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'CNY', 189.60, 198.30, 180.90, 191.50, 187.70
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-16','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'GBP', 1748.30, 1783.20, 1713.40, 1766.50, 1730.10
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-16','YYYY-MM-DD') AND a.round_no = 1;

/* 2026-06-17 1회차 */
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'USD', 1382.00, 1405.60, 1358.40, 1395.70, 1368.30
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-17','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'JPY', 880.10, 896.80, 863.40, 888.80, 871.40
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-17','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'EUR', 1491.00, 1520.60, 1461.40, 1505.90, 1476.10
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-17','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'CNY', 190.10, 198.80, 181.40, 192.00, 188.20
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-17','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'GBP', 1751.00, 1785.90, 1716.10, 1769.20, 1732.80
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-17','YYYY-MM-DD') AND a.round_no = 1;

/* 2026-06-17 2회차 (최신 - 고시표 기본 표시) */
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'USD', 1385.40, 1409.00, 1361.80, 1399.10, 1371.70
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-17','YYYY-MM-DD') AND a.round_no = 2;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'JPY', 881.20, 897.90, 864.50, 889.90, 872.50
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-17','YYYY-MM-DD') AND a.round_no = 2;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'EUR', 1492.50, 1522.10, 1462.90, 1507.40, 1477.60
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-17','YYYY-MM-DD') AND a.round_no = 2;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'CNY', 190.40, 199.10, 181.70, 192.30, 188.50
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-17','YYYY-MM-DD') AND a.round_no = 2;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'GBP', 1752.60, 1787.50, 1717.70, 1770.80, 1734.40
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-17','YYYY-MM-DD') AND a.round_no = 2;

/* ---------- 4. 외화계좌 (USD) + 초기 거래원장 ---------- */
INSERT INTO FX_ACCOUNT (fx_account_id, customer_id, product_id, currency_code, account_no, balance, status_code)
     VALUES (SEQ_FX_ACCOUNT.NEXTVAL, 1, 1, 'USD', 'USD-110-0001', 1500.00, 'NORMAL');

INSERT INTO FX_ACCOUNT_TRANSACTION (tx_id, fx_account_id, tx_type_code, fx_amount, balance_after, applied_rate, krw_amount, description)
SELECT SEQ_FX_TX.NEXTVAL, fa.fx_account_id, 'DEPOSIT', 1000.00, 1000.00, 1380.00, 1380000.00, '외화 보통예금 초기 입금'
  FROM FX_ACCOUNT fa WHERE fa.account_no = 'USD-110-0001';
INSERT INTO FX_ACCOUNT_TRANSACTION (tx_id, fx_account_id, tx_type_code, fx_amount, balance_after, applied_rate, krw_amount, description)
SELECT SEQ_FX_TX.NEXTVAL, fa.fx_account_id, 'DEPOSIT', 500.00, 1500.00, 1382.00, 691000.00, '외화 추가 입금'
  FROM FX_ACCOUNT fa WHERE fa.account_no = 'USD-110-0001';

/* ---------- 5. 받을 외화송금 (입금대기 PENDING) ---------- */
INSERT INTO FX_INCOMING_REMITTANCE (incoming_id, customer_id, fx_account_id, currency_code, fx_amount, sender_name, sender_bank, status_code)
SELECT SEQ_INCOMING.NEXTVAL, 1, fa.fx_account_id, 'USD', 300.00, 'JOHN SMITH', 'CITIBANK N.A.', 'PENDING'
  FROM FX_ACCOUNT fa WHERE fa.account_no = 'USD-110-0001';

/* ---------- 6. 해외송금 수취인 (재사용 마스터) ---------- */
INSERT INTO FX_REMITTANCE_BENEFICIARY (beneficiary_id, customer_id, country_code, bank_code, beneficiary_name, account_no, swift_code, address)
     VALUES (SEQ_BENEFICIARY.NEXTVAL, 1, 'US', 'CITIUS33', 'JOHN SMITH', '1234567890', 'CITIUS33', '123 Main St, New York, USA');

COMMIT;
