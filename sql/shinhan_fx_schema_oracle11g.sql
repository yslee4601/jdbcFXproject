/* ============================================================
   신한은행 외환 미니 계정계 - 물리 스키마 (Oracle 11g XE)
   대상: SQL Developer 실행
   특징: 11g는 IDENTITY 미지원 -> SEQUENCE 방식 PK 생성
        모든 금액은 NUMBER(18,2), 환율은 NUMBER(15,4)
   ============================================================ */

/* ============ 0. DROP (재실행용 - 자식 -> 부모 순서) ============ */
DROP TABLE FX_TRADE                        CASCADE CONSTRAINTS;
DROP TABLE FX_INCOMING_REMITTANCE          CASCADE CONSTRAINTS;
DROP TABLE FX_REMITTANCE_STATUS_HISTORY    CASCADE CONSTRAINTS;
DROP TABLE FX_REMITTANCE                    CASCADE CONSTRAINTS;
DROP TABLE FX_REMITTANCE_BENEFICIARY        CASCADE CONSTRAINTS;
DROP TABLE FX_EXG_ORDER_STATUS_HIST CASCADE CONSTRAINTS;
DROP TABLE FX_EXCHANGE_ORDER                CASCADE CONSTRAINTS;
DROP TABLE FX_ACCOUNT_TRANSACTION          CASCADE CONSTRAINTS;
DROP TABLE FX_ACCOUNT                       CASCADE CONSTRAINTS;
DROP TABLE FX_DEPOSIT_PRODUCT               CASCADE CONSTRAINTS;
DROP TABLE FX_RATE_ALERT_HISTORY           CASCADE CONSTRAINTS;
DROP TABLE FX_RATE_ALERT                    CASCADE CONSTRAINTS;
DROP TABLE FX_EXCHANGE_RATE                 CASCADE CONSTRAINTS;
DROP TABLE FX_RATE_ANNOUNCEMENT            CASCADE CONSTRAINTS;
DROP TABLE ACCOUNT                          CASCADE CONSTRAINTS;
DROP TABLE CUSTOMER_CONTACT                 CASCADE CONSTRAINTS;
DROP TABLE CUSTOMER                         CASCADE CONSTRAINTS;
DROP TABLE BRANCH                           CASCADE CONSTRAINTS;
DROP TABLE BANK                             CASCADE CONSTRAINTS;
DROP TABLE COUNTRY                          CASCADE CONSTRAINTS;
DROP TABLE CURRENCY                         CASCADE CONSTRAINTS;

DROP SEQUENCE SEQ_CUSTOMER;
DROP SEQUENCE SEQ_CONTACT;
DROP SEQUENCE SEQ_ACCOUNT;
DROP SEQUENCE SEQ_RATE_ANN;
DROP SEQUENCE SEQ_FX_RATE;
DROP SEQUENCE SEQ_RATE_ALERT;
DROP SEQUENCE SEQ_ALERT_HIST;
DROP SEQUENCE SEQ_FX_PRODUCT;
DROP SEQUENCE SEQ_FX_ACCOUNT;
DROP SEQUENCE SEQ_FX_TX;
DROP SEQUENCE SEQ_EXG_ORDER;
DROP SEQUENCE SEQ_EXG_HIST;
DROP SEQUENCE SEQ_BENEFICIARY;
DROP SEQUENCE SEQ_REMIT;
DROP SEQUENCE SEQ_REMIT_HIST;
DROP SEQUENCE SEQ_INCOMING;
DROP SEQUENCE SEQ_FX_TRADE;

/* ============ 1. 시퀀스 ============ */
CREATE SEQUENCE SEQ_CUSTOMER     START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_CONTACT      START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_ACCOUNT      START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_RATE_ANN     START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_FX_RATE      START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_RATE_ALERT   START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_ALERT_HIST   START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_FX_PRODUCT   START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_FX_ACCOUNT   START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_FX_TX        START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_EXG_ORDER    START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_EXG_HIST     START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_BENEFICIARY  START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_REMIT        START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_REMIT_HIST   START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_INCOMING     START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_FX_TRADE     START WITH 1 INCREMENT BY 1 NOCACHE;

/* ============ 2. 공통/기준정보 ============ */
CREATE TABLE CURRENCY (
    currency_code  VARCHAR2(3)   NOT NULL,
    currency_name  VARCHAR2(50)  NOT NULL,
    unit           NUMBER(10)    DEFAULT 1 NOT NULL,
    CONSTRAINT PK_CURRENCY PRIMARY KEY (currency_code)
);

CREATE TABLE COUNTRY (
    country_code  VARCHAR2(3)   NOT NULL,
    country_name  VARCHAR2(60)  NOT NULL,
    CONSTRAINT PK_COUNTRY PRIMARY KEY (country_code)
);

CREATE TABLE BANK (
    bank_code   VARCHAR2(20)  NOT NULL,
    bank_name   VARCHAR2(100) NOT NULL,
    swift_code  VARCHAR2(11),
    CONSTRAINT PK_BANK PRIMARY KEY (bank_code)
);

CREATE TABLE BRANCH (
    branch_code  VARCHAR2(10)  NOT NULL,
    branch_name  VARCHAR2(100) NOT NULL,
    CONSTRAINT PK_BRANCH PRIMARY KEY (branch_code)
);

CREATE TABLE CUSTOMER (
    customer_id      NUMBER         NOT NULL,
    name             VARCHAR2(50)   NOT NULL,
    resident_no_enc  VARCHAR2(200),
    login_id         VARCHAR2(50)   NOT NULL,
    status_code      VARCHAR2(20)   DEFAULT 'ACTIVE' NOT NULL,
    created_at       DATE           DEFAULT SYSDATE  NOT NULL,
    CONSTRAINT PK_CUSTOMER PRIMARY KEY (customer_id),
    CONSTRAINT UK_CUSTOMER_LOGIN UNIQUE (login_id)
);

CREATE TABLE CUSTOMER_CONTACT (
    contact_id     NUMBER        NOT NULL,
    customer_id    NUMBER        NOT NULL,
    contact_type   VARCHAR2(10)  NOT NULL,
    contact_value  VARCHAR2(100) NOT NULL,
    sms_yn         CHAR(1)       DEFAULT 'N' NOT NULL,
    CONSTRAINT PK_CONTACT PRIMARY KEY (contact_id),
    CONSTRAINT FK_CONTACT_CUST FOREIGN KEY (customer_id) REFERENCES CUSTOMER (customer_id),
    CONSTRAINT CK_CONTACT_TYPE CHECK (contact_type IN ('MOBILE','EMAIL')),
    CONSTRAINT CK_CONTACT_SMS  CHECK (sms_yn IN ('Y','N'))
);

CREATE TABLE ACCOUNT (
    account_id   NUMBER        NOT NULL,
    customer_id  NUMBER        NOT NULL,
    account_no   VARCHAR2(30)  NOT NULL,
    balance      NUMBER(18,2)  DEFAULT 0 NOT NULL,
    status_code  VARCHAR2(20)  DEFAULT 'NORMAL' NOT NULL,
    CONSTRAINT PK_ACCOUNT PRIMARY KEY (account_id),
    CONSTRAINT UK_ACCOUNT_NO UNIQUE (account_no),
    CONSTRAINT FK_ACCOUNT_CUST FOREIGN KEY (customer_id) REFERENCES CUSTOMER (customer_id)
);

/* ============ 3. 환율 도메인 ============ */
CREATE TABLE FX_RATE_ANNOUNCEMENT (
    announce_id    NUMBER        NOT NULL,
    announce_date  DATE          NOT NULL,
    round_no       NUMBER(4)     NOT NULL,
    announce_time  VARCHAR2(8),
    CONSTRAINT PK_RATE_ANN PRIMARY KEY (announce_id),
    CONSTRAINT UK_RATE_ANN UNIQUE (announce_date, round_no)
);

CREATE TABLE FX_EXCHANGE_RATE (
    rate_id        NUMBER        NOT NULL,
    announce_id    NUMBER        NOT NULL,
    currency_code  VARCHAR2(3)   NOT NULL,
    base_rate      NUMBER(15,4)  NOT NULL,
    cash_buy       NUMBER(15,4),
    cash_sell      NUMBER(15,4),
    send_rate      NUMBER(15,4),
    receive_rate   NUMBER(15,4),
    CONSTRAINT PK_FX_RATE PRIMARY KEY (rate_id),
    CONSTRAINT UK_FX_RATE UNIQUE (announce_id, currency_code),
    CONSTRAINT FK_FX_RATE_ANN  FOREIGN KEY (announce_id)   REFERENCES FX_RATE_ANNOUNCEMENT (announce_id),
    CONSTRAINT FK_FX_RATE_CUR  FOREIGN KEY (currency_code) REFERENCES CURRENCY (currency_code)
);

CREATE TABLE FX_RATE_ALERT (
    alert_id       NUMBER        NOT NULL,
    customer_id    NUMBER        NOT NULL,
    currency_code  VARCHAR2(3)   NOT NULL,
    rate_type      VARCHAR2(20)  DEFAULT 'BASE' NOT NULL,
    target_rate    NUMBER(15,4)  NOT NULL,
    direction      VARCHAR2(3)   NOT NULL,
    active_yn      CHAR(1)       DEFAULT 'Y' NOT NULL,
    created_at     DATE          DEFAULT SYSDATE NOT NULL,
    CONSTRAINT PK_RATE_ALERT PRIMARY KEY (alert_id),
    CONSTRAINT FK_ALERT_CUST FOREIGN KEY (customer_id)   REFERENCES CUSTOMER (customer_id),
    CONSTRAINT FK_ALERT_CUR  FOREIGN KEY (currency_code) REFERENCES CURRENCY (currency_code),
    CONSTRAINT CK_ALERT_DIR  CHECK (direction IN ('GTE','LTE')),
    CONSTRAINT CK_ALERT_ACT  CHECK (active_yn IN ('Y','N'))
);

CREATE TABLE FX_RATE_ALERT_HISTORY (
    history_id   NUMBER        NOT NULL,
    alert_id     NUMBER        NOT NULL,
    announce_id  NUMBER        NOT NULL,
    sent_rate    NUMBER(15,4)  NOT NULL,
    sent_at      DATE          DEFAULT SYSDATE NOT NULL,
    result_code  VARCHAR2(20)  DEFAULT 'SENT' NOT NULL,
    CONSTRAINT PK_ALERT_HIST PRIMARY KEY (history_id),
    CONSTRAINT FK_AHIST_ALERT FOREIGN KEY (alert_id)    REFERENCES FX_RATE_ALERT (alert_id),
    CONSTRAINT FK_AHIST_ANN   FOREIGN KEY (announce_id) REFERENCES FX_RATE_ANNOUNCEMENT (announce_id)
);

/* ============ 4. 외화예금 도메인 ============ */
CREATE TABLE FX_DEPOSIT_PRODUCT (
    product_id     NUMBER        NOT NULL,
    product_name   VARCHAR2(100) NOT NULL,
    product_type   VARCHAR2(20)  NOT NULL,
    currency_code  VARCHAR2(3),
    base_rate      NUMBER(15,4),
    CONSTRAINT PK_FX_PRODUCT PRIMARY KEY (product_id),
    CONSTRAINT CK_PRODUCT_TYPE CHECK (product_type IN ('NORMAL','TIME','INSTALL'))
);

CREATE TABLE FX_ACCOUNT (
    fx_account_id  NUMBER        NOT NULL,
    customer_id    NUMBER        NOT NULL,
    product_id     NUMBER        NOT NULL,
    currency_code  VARCHAR2(3)   NOT NULL,
    account_no     VARCHAR2(30)  NOT NULL,
    balance        NUMBER(18,2)  DEFAULT 0 NOT NULL,
    status_code    VARCHAR2(20)  DEFAULT 'NORMAL' NOT NULL,
    opened_at      DATE          DEFAULT SYSDATE NOT NULL,
    maturity_date  DATE,
    CONSTRAINT PK_FX_ACCOUNT PRIMARY KEY (fx_account_id),
    CONSTRAINT UK_FX_ACCOUNT_NO UNIQUE (account_no),
    CONSTRAINT FK_FXACC_CUST FOREIGN KEY (customer_id)   REFERENCES CUSTOMER (customer_id),
    CONSTRAINT FK_FXACC_PROD FOREIGN KEY (product_id)    REFERENCES FX_DEPOSIT_PRODUCT (product_id),
    CONSTRAINT FK_FXACC_CUR  FOREIGN KEY (currency_code) REFERENCES CURRENCY (currency_code),
    CONSTRAINT CK_FXACC_STAT CHECK (status_code IN ('NORMAL','CLOSED'))
);

CREATE TABLE FX_ACCOUNT_TRANSACTION (
    tx_id          NUMBER        NOT NULL,
    fx_account_id  NUMBER        NOT NULL,
    tx_type_code   VARCHAR2(20)  NOT NULL,
    fx_amount      NUMBER(18,2)  NOT NULL,
    balance_after  NUMBER(18,2)  NOT NULL,
    applied_rate   NUMBER(15,4),
    krw_amount     NUMBER(18,2),
    ref_type       VARCHAR2(20),
    ref_id         NUMBER,
    tx_at          DATE          DEFAULT SYSDATE NOT NULL,
    description    VARCHAR2(200),
    CONSTRAINT PK_FX_TX PRIMARY KEY (tx_id),
    CONSTRAINT FK_FXTX_ACC FOREIGN KEY (fx_account_id) REFERENCES FX_ACCOUNT (fx_account_id),
    CONSTRAINT CK_FXTX_TYPE CHECK (tx_type_code IN
        ('DEPOSIT','WITHDRAW','INTEREST','BUY','SELL','REMIT_IN','CLOSE'))
);

CREATE TABLE FX_TRADE (
    trade_id        NUMBER        NOT NULL,
    customer_id     NUMBER        NOT NULL,
    fx_account_id   NUMBER        NOT NULL,
    krw_account_id  NUMBER        NOT NULL,
    currency_code   VARCHAR2(3)   NOT NULL,
    trade_type      VARCHAR2(4)   NOT NULL,
    rate_type       VARCHAR2(10)  DEFAULT 'NOW' NOT NULL,
    fx_amount       NUMBER(18,2)  NOT NULL,
    applied_rate    NUMBER(15,4),
    krw_amount      NUMBER(18,2),
    reservation_yn  CHAR(1)       DEFAULT 'N' NOT NULL,
    target_rate     NUMBER(15,4),
    status_code     VARCHAR2(20)  DEFAULT 'DONE' NOT NULL,
    traded_at       DATE          DEFAULT SYSDATE NOT NULL,
    CONSTRAINT PK_FX_TRADE PRIMARY KEY (trade_id),
    CONSTRAINT FK_TRADE_CUST   FOREIGN KEY (customer_id)    REFERENCES CUSTOMER (customer_id),
    CONSTRAINT FK_TRADE_FXACC  FOREIGN KEY (fx_account_id)  REFERENCES FX_ACCOUNT (fx_account_id),
    CONSTRAINT FK_TRADE_KRWACC FOREIGN KEY (krw_account_id) REFERENCES ACCOUNT (account_id),
    CONSTRAINT FK_TRADE_CUR    FOREIGN KEY (currency_code)  REFERENCES CURRENCY (currency_code),
    CONSTRAINT CK_TRADE_TYPE   CHECK (trade_type IN ('BUY','SELL')),
    CONSTRAINT CK_TRADE_RATET  CHECK (rate_type IN ('NOW','FIXED')),
    CONSTRAINT CK_TRADE_RSV    CHECK (reservation_yn IN ('Y','N'))
);

/* ============ 5. 환전 도메인 ============ */
CREATE TABLE FX_EXCHANGE_ORDER (
    order_id              NUMBER        NOT NULL,
    customer_id           NUMBER        NOT NULL,
    currency_code         VARCHAR2(3)   NOT NULL,
    withdrawal_account_id NUMBER        NOT NULL,
    receive_branch_code   VARCHAR2(10),
    fx_amount             NUMBER(18,2)  NOT NULL,
    applied_rate          NUMBER(15,4)  NOT NULL,
    krw_amount            NUMBER(18,2)  NOT NULL,
    receive_method_code   VARCHAR2(20)  NOT NULL,
    receive_date          DATE,
    status_code           VARCHAR2(20)  DEFAULT 'REQUESTED' NOT NULL,
    requested_at          DATE          DEFAULT SYSDATE NOT NULL,
    CONSTRAINT PK_EXG_ORDER PRIMARY KEY (order_id),
    CONSTRAINT FK_EXG_CUST   FOREIGN KEY (customer_id)           REFERENCES CUSTOMER (customer_id),
    CONSTRAINT FK_EXG_CUR    FOREIGN KEY (currency_code)         REFERENCES CURRENCY (currency_code),
    CONSTRAINT FK_EXG_ACC    FOREIGN KEY (withdrawal_account_id) REFERENCES ACCOUNT (account_id),
    CONSTRAINT FK_EXG_BRANCH FOREIGN KEY (receive_branch_code)   REFERENCES BRANCH (branch_code),
    CONSTRAINT CK_EXG_METHOD CHECK (receive_method_code IN ('BRANCH','AIRPORT','FX_ACCOUNT'))
);

CREATE TABLE FX_EXG_ORDER_STATUS_HIST (
    history_id   NUMBER        NOT NULL,
    order_id     NUMBER        NOT NULL,
    status_code  VARCHAR2(20)  NOT NULL,
    changed_at   DATE          DEFAULT SYSDATE NOT NULL,
    memo         VARCHAR2(200),
    CONSTRAINT PK_EXG_HIST PRIMARY KEY (history_id),
    CONSTRAINT FK_EXGHIST_ORDER FOREIGN KEY (order_id) 
        REFERENCES FX_EXCHANGE_ORDER (order_id)
);

/* ============ 6. 송금 도메인 ============ */
CREATE TABLE FX_REMITTANCE_BENEFICIARY (
    beneficiary_id    NUMBER        NOT NULL,
    customer_id       NUMBER        NOT NULL,
    country_code      VARCHAR2(3)   NOT NULL,
    bank_code         VARCHAR2(20),
    beneficiary_name  VARCHAR2(100) NOT NULL,
    account_no        VARCHAR2(50)  NOT NULL,
    swift_code        VARCHAR2(11),
    address           VARCHAR2(200),
    CONSTRAINT PK_BENEFICIARY PRIMARY KEY (beneficiary_id),
    CONSTRAINT FK_BENE_CUST    FOREIGN KEY (customer_id)  REFERENCES CUSTOMER (customer_id),
    CONSTRAINT FK_BENE_COUNTRY FOREIGN KEY (country_code) REFERENCES COUNTRY (country_code),
    CONSTRAINT FK_BENE_BANK    FOREIGN KEY (bank_code)    REFERENCES BANK (bank_code)
);

CREATE TABLE FX_REMITTANCE (
    remittance_id         NUMBER        NOT NULL,
    customer_id           NUMBER        NOT NULL,
    beneficiary_id        NUMBER        NOT NULL,
    currency_code         VARCHAR2(3)   NOT NULL,
    withdrawal_account_id NUMBER        NOT NULL,
    fx_amount             NUMBER(18,2)  NOT NULL,
    applied_rate          NUMBER(15,4)  NOT NULL,
    krw_amount            NUMBER(18,2)  NOT NULL,
    send_fee              NUMBER(18,2)  DEFAULT 0 NOT NULL,
    cable_charge          NUMBER(18,2)  DEFAULT 0 NOT NULL,
    purpose_code          VARCHAR2(20),
    status_code           VARCHAR2(20)  DEFAULT 'REQUESTED' NOT NULL,
    requested_at          DATE          DEFAULT SYSDATE NOT NULL,
    CONSTRAINT PK_REMIT PRIMARY KEY (remittance_id),
    CONSTRAINT FK_REMIT_CUST FOREIGN KEY (customer_id)           REFERENCES CUSTOMER (customer_id),
    CONSTRAINT FK_REMIT_BENE FOREIGN KEY (beneficiary_id)        REFERENCES FX_REMITTANCE_BENEFICIARY (beneficiary_id),
    CONSTRAINT FK_REMIT_CUR  FOREIGN KEY (currency_code)         REFERENCES CURRENCY (currency_code),
    CONSTRAINT FK_REMIT_ACC  FOREIGN KEY (withdrawal_account_id) REFERENCES ACCOUNT (account_id)
);

CREATE TABLE FX_REMITTANCE_STATUS_HISTORY (
    history_id     NUMBER        NOT NULL,
    remittance_id  NUMBER        NOT NULL,
    status_code    VARCHAR2(20)  NOT NULL,
    changed_at     DATE          DEFAULT SYSDATE NOT NULL,
    CONSTRAINT PK_REMIT_HIST PRIMARY KEY (history_id),
    CONSTRAINT FK_RHIST_REMIT FOREIGN KEY (remittance_id) REFERENCES FX_REMITTANCE (remittance_id)
);

CREATE TABLE FX_INCOMING_REMITTANCE (
    incoming_id    NUMBER        NOT NULL,
    customer_id    NUMBER        NOT NULL,
    fx_account_id  NUMBER        NOT NULL,
    currency_code  VARCHAR2(3)   NOT NULL,
    fx_amount      NUMBER(18,2)  NOT NULL,
    sender_name    VARCHAR2(100),
    sender_bank    VARCHAR2(100),
    status_code    VARCHAR2(20)  DEFAULT 'PENDING' NOT NULL,
    received_at    DATE          DEFAULT SYSDATE NOT NULL,
    CONSTRAINT PK_INCOMING PRIMARY KEY (incoming_id),
    CONSTRAINT FK_INCOMING_CUST FOREIGN KEY (customer_id)   REFERENCES CUSTOMER (customer_id),
    CONSTRAINT FK_INCOMING_ACC  FOREIGN KEY (fx_account_id) REFERENCES FX_ACCOUNT (fx_account_id),
    CONSTRAINT FK_INCOMING_CUR  FOREIGN KEY (currency_code) REFERENCES CURRENCY (currency_code),
    CONSTRAINT CK_INCOMING_STAT CHECK (status_code IN ('PENDING','CREDITED'))
);

/* ============ 7. 인덱스 (FK 및 자주 쓰는 조회 컬럼) ============ */
CREATE INDEX IX_FX_RATE_CUR     ON FX_EXCHANGE_RATE (currency_code);
CREATE INDEX IX_RATE_ANN_DATE   ON FX_RATE_ANNOUNCEMENT (announce_date);
CREATE INDEX IX_FXTX_ACC_DATE   ON FX_ACCOUNT_TRANSACTION (fx_account_id, tx_at);
CREATE INDEX IX_EXG_CUST        ON FX_EXCHANGE_ORDER (customer_id, requested_at);
CREATE INDEX IX_REMIT_CUST      ON FX_REMITTANCE (customer_id, requested_at);
CREATE INDEX IX_FXACC_CUST      ON FX_ACCOUNT (customer_id);
CREATE INDEX IX_TRADE_CUST      ON FX_TRADE (customer_id, traded_at);

/* ============ 8. 테이블 코멘트 ============ */
COMMENT ON TABLE CURRENCY               IS '통화 기준정보';
COMMENT ON TABLE CUSTOMER               IS '고객';
COMMENT ON TABLE ACCOUNT                IS '원화 결제계좌(환전/송금 출금, 매매 정산)';
COMMENT ON TABLE FX_RATE_ANNOUNCEMENT   IS '환율 고시 회차 헤더(마스터)';
COMMENT ON TABLE FX_EXCHANGE_RATE       IS '회차별 통화 환율(디테일)';
COMMENT ON TABLE FX_RATE_ALERT          IS '지정환율 SMS 통지 신청';
COMMENT ON TABLE FX_ACCOUNT             IS '외화계좌';
COMMENT ON TABLE FX_ACCOUNT_TRANSACTION IS '외화계좌 거래원장(append-only, balance_after 스냅샷)';
COMMENT ON TABLE FX_TRADE               IS '외화 매입/매도 거래';
COMMENT ON TABLE FX_EXCHANGE_ORDER      IS '인터넷 환전 신청';
COMMENT ON TABLE FX_REMITTANCE          IS '해외송금(출금)';
COMMENT ON TABLE FX_INCOMING_REMITTANCE IS '받을외화송금(입금)';
COMMENT ON COLUMN FX_ACCOUNT_TRANSACTION.balance_after IS '거래 직후 외화잔액 스냅샷';
COMMENT ON COLUMN FX_ACCOUNT_TRANSACTION.ref_type      IS '연결 출처(ORDER/TRADE/REMIT) - 논리참조';
COMMENT ON COLUMN FX_EXCHANGE_ORDER.applied_rate       IS '거래시점 적용환율 스냅샷(이력보존)';

/* ============ 9. 최소 기준 데이터 (FK 동작 확인용) ============ */
INSERT INTO CURRENCY VALUES ('USD', '미국 달러', 1);
INSERT INTO CURRENCY VALUES ('JPY', '일본 엔', 100);
INSERT INTO CURRENCY VALUES ('EUR', '유로', 1);
INSERT INTO CURRENCY VALUES ('CNY', '중국 위안', 1);
INSERT INTO CURRENCY VALUES ('GBP', '영국 파운드', 1);

INSERT INTO COUNTRY VALUES ('US', '미국');
INSERT INTO COUNTRY VALUES ('JP', '일본');
INSERT INTO COUNTRY VALUES ('CN', '중국');

INSERT INTO BANK VALUES ('SHBKKRSE', '신한은행', 'SHBKKRSE');
INSERT INTO BANK VALUES ('CITIUS33', 'CITIBANK N.A.', 'CITIUS33');

INSERT INTO BRANCH VALUES ('0001', '본점영업부');
INSERT INTO BRANCH VALUES ('0501', '인천국제공항점');

INSERT INTO CUSTOMER (customer_id, name, login_id)
     VALUES (SEQ_CUSTOMER.NEXTVAL, '홍길동', 'gildong');
INSERT INTO ACCOUNT (account_id, customer_id, account_no, balance)
     VALUES (SEQ_ACCOUNT.NEXTVAL, 1, '110-123-456789', 5000000);

INSERT INTO FX_DEPOSIT_PRODUCT (product_id, product_name, product_type, currency_code, base_rate)
     VALUES (SEQ_FX_PRODUCT.NEXTVAL, '외화보통예금', 'NORMAL', 'USD', 0.1);

COMMIT;
