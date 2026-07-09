============================================================
 신한은행 외환 미니뱅킹 (JDBC 콘솔) - 배포/실행 안내
============================================================

[ 구성 파일 ]
  shinhan-fx.jar          실행 가능 JAR (Main-Class 지정됨)
  lib/ojdbc8.jar          Oracle JDBC 드라이버 (JAR 매니페스트 Class-Path 로 로드)
  db.properties           DB 접속 정보 (이 파일만 수정하면 다른 DB로 접속 가능)
  sql/                    DB 스키마/시드 스크립트
    shinhan_fx_schema_oracle11g.sql   테이블/시퀀스 생성 + 기준데이터
    shinhan_fx_seed.sql               화면 시연용 데모 데이터
    shinhan_fx_seed_graph.sql         기간별 변동 그래프용 과거 환율
  run.bat                 실행 스크립트

[ 다른 PC에서 실행하기 위한 준비물 ]
  1) JDK 17 설치 (java -version 으로 확인)
  2) 접속 가능한 Oracle DB (기본: Oracle 11g XE, localhost:1521, SID xe)

[ 최초 1회 DB 준비 ]
  Oracle 관리자(sysdba)에서 사용자 생성:
     CREATE USER shinhan_fx_1 IDENTIFIED BY 1234;
     GRANT CONNECT, RESOURCE TO shinhan_fx_1;
     ALTER USER shinhan_fx_1 QUOTA UNLIMITED ON USERS;
  그 후 shinhan_fx_1 계정으로 아래 순서로 실행(SQL Developer 또는 sqlplus):
     1. sql/shinhan_fx_schema_oracle11g.sql
     2. sql/shinhan_fx_seed.sql
     3. sql/shinhan_fx_seed_graph.sql   (기간별 변동 그래프용 과거 환율)

[ ★ 발표 PC에서 실행 (다른 PC에서 내 DB로 접속) ★ ]
  핵심 2가지:
   1) jar 파일 하나만 복사하면 안 됨 → "dist 폴더 통째로" 복사.
      (lib/ojdbc8.jar 이 jar 옆에 있어야 자동 로드됨. ojdbc8 "설치" 같은 건 필요 없음.)
      폴더 안에서  java -jar shinhan-fx.jar  또는 run.bat 실행.
   2) db.properties 의 db.url 을 localhost 가 아니라 "DB가 있는 내 PC의 IP" 로 변경.
        예) db.url=jdbc:oracle:thin:@192.168.0.15:1521:xe
      (발표 PC 입장에서 localhost 는 발표 PC 자신을 의미하므로 반드시 IP 로!)
      내 PC IP 확인:  명령창에서  ipconfig  -> IPv4 주소
   참고) DB 쪽(내 PC)은 Oracle 리스너 1521 포트가 열려 있고
        방화벽에서 1521 인바운드가 허용돼야 외부 PC가 접속할 수 있음.

[ 접속정보 변경 ]
  DB 주소/계정/비번이 다르면 db.properties 를 수정:
     db.url=jdbc:oracle:thin:@<호스트>:<포트>:<SID>
     db.user=<계정>
     db.password=<비번>

[ 실행 ]
  run.bat 더블클릭  (또는 콘솔에서)
     java -Dfile.encoding=UTF-8 -jar shinhan-fx.jar
  로그인 ID 입력 화면에서 시연 계정 'gildong' 입력.

[ 한글 깨짐 시 ]
  Windows 콘솔에서 한글이 깨지면 run.bat 의 chcp 65001 설정과
  -Dfile.encoding=UTF-8 옵션이 적용되었는지 확인.

[ 환율 고시표 파일 저장 ]
  환율 > 고시표 파일 저장(CSV) 실행 시 실행 폴더의 exports/ 에 CSV 가 생성됨.
============================================================
