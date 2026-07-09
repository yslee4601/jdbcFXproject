# 신한은행 외환 도메인 클론 (학습 프로젝트)

## 목적
신한은행 웹사이트 외환 메뉴(환율/환전/송금/외화예금)의 화면 흐름을
콘솔 기반 MVC JDBC 프로그램으로 재현한다. 학습용이며 실제 송금/결제는 없다.

## 환경
- JDK 17
- Oracle 11g XE (localhost:1521, SID: xe)
- Eclipse + SQL Developer
- JDBC 드라이버: ojdbc8.jar (lib/ 에 위치, 클래스패스에 포함)

## 절대 규칙 (반드시 지킬 것)
- 순수 JDBC만 사용. Spring, MyBatis 등 프레임워크 금지.
- MVC로 관심사 분리: View ↔ Controller ↔ Service ↔ DAO ↔ DB
- SQL은 DAO 계층에만 둔다. View/Service에 SQL 작성 금지.
- DB 접속 정보(계정/비번)는 코드에 하드코딩하지 말고 db.properties로 분리.
- 콘솔 출력/입력은 한글로, 실제 신한은행 외환 메뉴 구조와 흐름을 그대로 재현.
- 커밋은 도메인 단위로 작게.

## 패키지 구조
src/com/shinhan/fx/
  Main.java                 # 진입점, 최상위 메뉴 루프
  common/
    DBConnection.java       # DriverManager 커넥션 + db.properties 로드
  view/                     # 콘솔 입출력 (Scanner, System.out)
  controller/               # 메뉴 흐름 제어
  service/                  # 비즈니스 로직
  dao/                      # JDBC SQL 실행
  dto/                      # 데이터 객체(VO)
  ↑ 위 계층을 도메인별로: exchange(환율) / exchg(환전) /
    remittance(송금) / deposit(외화예금) 하위 패키지로 구성

## 빌드 / 실행
- 컴파일: javac -encoding UTF-8 -cp "lib/ojdbc8.jar" -d bin (소스경로)
- 실행:   java -cp "bin;lib/ojdbc8.jar" com.shinhan.fx.Main
- 배포:   ojdbc8.jar 포함한 실행 가능 jar (Main-Class 매니페스트 지정)

## 작업 진행 순서 (할 일)
1~2. 외환 4개 하위도메인 화면 캡처 → docs/captures/ 에 저장 (수동)
3~6. 캡처 기반 역공학: 엔티티 후보 → 정규화 → ERD → 관계 검토
7.   Oracle DDL + 더미데이터 SQL 작성 (sql/ 폴더)
8~9. MVC JDBC 콘솔 CRUD 구현 (도메인 단위로)
10.  실행 가능 jar 패키징 + 배포

## 주의 (task 10 배포)
- 다른 PC에서 "동일 실행"하려면 그 PC에도 JDK 17 + 접속 가능한 Oracle DB가 필요.
- 따라서 jar와 함께 sql/ DDL·더미데이터 스크립트, db.properties 예시를 같이 배포.