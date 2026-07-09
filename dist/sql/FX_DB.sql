-- 테이블이 제대로 만들어졌는지 확인
SELECT table_name FROM user_tables ORDER BY table_name;

-- 시퀀스 확인
SELECT sequence_name FROM user_sequences ORDER BY sequence_name;

-- 기준 데이터 INSERT 확인
SELECT * FROM CURRENCY;
SELECT * FROM CUSTOMER;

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