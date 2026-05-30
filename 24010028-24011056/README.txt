포르쉐코리아 수입차 판매 DB 시스템

1. Eclipse에서 File > Import > Existing Projects into Workspace로 이 폴더를 import합니다.
2. MySQL 서버를 실행하고 root 비밀번호가 1234인지 확인합니다.
3. MySQL에서 DBTEST 데이터베이스를 먼저 만듭니다.
   CREATE DATABASE DBTEST DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
   또는 DBTEST_init.sql을 MySQL Workbench에서 root 계정으로 실행합니다.
4. MySQL Connector/J jar 파일은 프로젝트 lib 폴더에 포함되어 있습니다.
   Eclipse Build Path에는 lib/mysql-connector-j-9.7.0.jar가 상대경로로 등록되어 있습니다.
5. Main.java 실행
6. 최초 실행 후 관리자 admin/****로 로그인합니다.
7. 관리자 첫 번째 메뉴 "데이터베이스 초기화"를 실행합니다.

주의:
- 과제 조건의 "수업시간에 제공된 접속 코드와 동일" 조건 때문에
  DBUtil.java의 getConnection 부분은 교수님 샘플 코드와 반드시 비교하세요.
- 실행 환경은 JDK 24 이상을 사용합니다.
- GUI는 Swing만 사용했습니다.
- 샘플 데이터:
  USER_ACCOUNT 4명, CAR_MODEL 16개, IMPORT_HISTORY 50건,
  VEHICLE 45대, CUSTOMER 12명, SALE 20건
- 빠른 로그인:
  관리자 admin/****, 세일즈맨 sales1/****, sales2/****, sales3/****
