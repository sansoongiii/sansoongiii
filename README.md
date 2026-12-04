## 삼숭이 게임 - 역할별 릴레이 제시어 맞히기 게임

### 기술 스택 
- 언어 및 기본 기술 : Java 21 / Swing GUI
- 통신 : Java Socket / 멀티스레드
- 데이터베이스 : MariaDB + HeidiSQL
- 버전 관리 및 협업 : Git/GitHub


### 실행 방법
#### 사전 설정
DB 담당 컴퓨터에 sql/samsoong2_db.sql 파일을 다운 받아서 <br>
데이터 베이스 이름 : game <br>
db port : 3307<br>
사용자 이름 : Tester<br>
사용자 passwd : 3soong<br>
로 설정한 로컬 db에 다운 받은 sql 파일을 불러와 db를 설정한다.<br>
이후 DB 담당 컴퓨터와 서버 담당 컴퓨터에서 각각 ipconfig로 ip를 조회한다.
#### 실행 
jar 파일 다운로드 후 서버를 맡는 컴퓨터에서 samsoong2_server.jar을 먼저 실행시킨 뒤, 사전 설정 단계에서 확인한 DB 담당 컴퓨터의 ip를 입력한다. 
플레이어가 사용할 컴퓨터에서 각각 samsoong2_client.jar를 실행한 뒤, 서버 담당 컴퓨터의 ip를 입력한다.
ip 연결이 완료되면 "연결 성공!"이 뜨면서 게임이 실행된다.
