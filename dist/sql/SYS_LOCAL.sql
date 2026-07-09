-- 사용자 생성 (스키마명은 원하는 걸로)
CREATE USER shinhan_fx_1 IDENTIFIED BY 1234;

-- 접속 권한
GRANT CONNECT, RESOURCE TO shinhan_fx_1;

-- 11g XE는 이것도 필요할 수 있음 (테이블스페이스 할당)
ALTER USER shinhan_fx_1 QUOTA UNLIMITED ON USERS;