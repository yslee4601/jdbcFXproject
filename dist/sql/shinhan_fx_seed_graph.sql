/* ============================================================
   신한은행 외환 미니뱅킹 - 기간별 변동 그래프용 과거 환율 시드
   실행 순서: schema -> shinhan_fx_seed.sql -> (이 파일)
   대상 계정: shinhan_fx_1
   목적: 기간별(일자별) 변동 그래프가 의미 있게 보이도록
        과거 영업일(2026-06-08 ~ 06-13) 환율을 추가한다.
   주의: 기존 시드의 06-16/06-17 회차와 (announce_date, round_no) 중복 없음. (1회 실행)
   ============================================================ */

/* ---------- 과거 고시 회차 (각 일자 1회차) ---------- */
INSERT INTO FX_RATE_ANNOUNCEMENT (announce_id, announce_date, round_no, announce_time)
     VALUES (SEQ_RATE_ANN.NEXTVAL, TO_DATE('2026-06-08','YYYY-MM-DD'), 1, '09:30:00');
INSERT INTO FX_RATE_ANNOUNCEMENT (announce_id, announce_date, round_no, announce_time)
     VALUES (SEQ_RATE_ANN.NEXTVAL, TO_DATE('2026-06-09','YYYY-MM-DD'), 1, '09:30:00');
INSERT INTO FX_RATE_ANNOUNCEMENT (announce_id, announce_date, round_no, announce_time)
     VALUES (SEQ_RATE_ANN.NEXTVAL, TO_DATE('2026-06-10','YYYY-MM-DD'), 1, '09:30:00');
INSERT INTO FX_RATE_ANNOUNCEMENT (announce_id, announce_date, round_no, announce_time)
     VALUES (SEQ_RATE_ANN.NEXTVAL, TO_DATE('2026-06-11','YYYY-MM-DD'), 1, '09:30:00');
INSERT INTO FX_RATE_ANNOUNCEMENT (announce_id, announce_date, round_no, announce_time)
     VALUES (SEQ_RATE_ANN.NEXTVAL, TO_DATE('2026-06-12','YYYY-MM-DD'), 1, '09:30:00');
INSERT INTO FX_RATE_ANNOUNCEMENT (announce_id, announce_date, round_no, announce_time)
     VALUES (SEQ_RATE_ANN.NEXTVAL, TO_DATE('2026-06-13','YYYY-MM-DD'), 1, '09:30:00');

/* ---------- 통화별 환율 ----------
   USD 매매기준율을 1372~1384 사이로 출렁이게 하여 그래프 변동이 보이도록.
   (현찰/송금 컬럼은 매매기준율 기준 ±로 단순 산출, 그래프는 base_rate만 사용) */

/* 2026-06-08 : USD 1372.0 (기간 최저) */
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'USD', 1372.00, 1395.40, 1348.60, 1385.70, 1358.30
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-08','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'JPY', 875.00, 891.60, 858.40, 883.70, 866.30
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-08','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'EUR', 1483.00, 1512.50, 1453.50, 1497.80, 1468.20
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-08','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'CNY', 188.90, 197.60, 180.20, 190.80, 187.00
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-08','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'GBP', 1743.00, 1777.90, 1708.10, 1761.20, 1724.80
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-08','YYYY-MM-DD') AND a.round_no = 1;

/* 2026-06-09 : USD 1377.5 */
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'USD', 1377.50, 1400.90, 1354.10, 1391.20, 1363.80
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-09','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'JPY', 877.30, 893.90, 860.70, 886.00, 868.60
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-09','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'EUR', 1486.50, 1516.00, 1457.00, 1501.30, 1471.70
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-09','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'CNY', 189.30, 198.00, 180.60, 191.20, 187.40
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-09','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'GBP', 1746.50, 1781.40, 1711.60, 1764.70, 1728.30
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-09','YYYY-MM-DD') AND a.round_no = 1;

/* 2026-06-10 : USD 1374.8 (다시 하락) */
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'USD', 1374.80, 1398.20, 1351.40, 1388.50, 1361.10
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-10','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'JPY', 876.10, 892.70, 859.50, 884.80, 867.40
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-10','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'EUR', 1485.00, 1514.50, 1455.50, 1499.80, 1470.20
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-10','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'CNY', 189.10, 197.80, 180.40, 191.00, 187.20
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-10','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'GBP', 1745.00, 1779.90, 1710.10, 1763.20, 1726.80
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-10','YYYY-MM-DD') AND a.round_no = 1;

/* 2026-06-11 : USD 1380.6 (반등) */
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'USD', 1380.60, 1404.00, 1357.20, 1394.30, 1366.90
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-11','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'JPY', 879.00, 895.60, 862.40, 887.70, 870.30
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-11','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'EUR', 1489.00, 1518.50, 1459.50, 1503.80, 1474.20
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-11','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'CNY', 189.70, 198.40, 181.00, 191.60, 187.80
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-11','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'GBP', 1749.50, 1784.40, 1714.60, 1767.70, 1731.30
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-11','YYYY-MM-DD') AND a.round_no = 1;

/* 2026-06-12 : USD 1379.2 */
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'USD', 1379.20, 1402.60, 1355.80, 1392.90, 1365.50
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-12','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'JPY', 878.60, 895.20, 862.00, 887.30, 869.90
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-12','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'EUR', 1488.40, 1517.90, 1458.90, 1503.20, 1473.60
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-12','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'CNY', 189.60, 198.30, 180.90, 191.50, 187.70
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-12','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'GBP', 1748.80, 1783.70, 1713.90, 1767.00, 1730.60
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-12','YYYY-MM-DD') AND a.round_no = 1;

/* 2026-06-13 : USD 1383.4 (상승) */
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'USD', 1383.40, 1406.80, 1360.00, 1397.10, 1369.70
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-13','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'JPY', 880.40, 897.00, 863.80, 889.10, 871.70
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-13','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'EUR', 1490.20, 1519.70, 1460.70, 1505.00, 1475.40
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-13','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'CNY', 189.90, 198.60, 181.20, 191.80, 188.00
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-13','YYYY-MM-DD') AND a.round_no = 1;
INSERT INTO FX_EXCHANGE_RATE (rate_id, announce_id, currency_code, base_rate, cash_buy, cash_sell, send_rate, receive_rate)
SELECT SEQ_FX_RATE.NEXTVAL, a.announce_id, 'GBP', 1750.20, 1785.10, 1715.30, 1768.40, 1732.00
  FROM FX_RATE_ANNOUNCEMENT a WHERE a.announce_date = TO_DATE('2026-06-13','YYYY-MM-DD') AND a.round_no = 1;

COMMIT;
