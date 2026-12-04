## 삼숭이 게임 - 역할별 릴레이 제시어 맞히기 게임

### 기술 스택 
- 언어 및 기본 기술 : Java 21 / Swing GUI
- 통신 : Java Socket / 멀티스레드
- 데이터베이스 : MariaDB + HeidiSQL
- 버전 관리 및 협업 : Git/GitHub


### 실행 방법
#### 사전 설정
DB가 존재하는 컴퓨터에서 ipconfig로 ip를 조회하고, DBManager.java의 URL에 기록된 ip와 일치하는지 확인한다.
#### 실행 
jar 파일 다운로드 후 서버를 맡을 컴퓨터에서 samsoong2_server.jar을 먼저 실행시키고, 
플레이할 컴퓨터에서 각각 samsoong2_client.jar를 실행한다.
