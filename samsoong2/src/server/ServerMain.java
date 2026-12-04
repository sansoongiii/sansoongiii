package server;

import java.io.IOException;
import java.sql.Connection;
import java.util.Scanner;

import server.db.DBManager;
import server.network.ClientManager;
import server.network.GameServer;
import server.repo.PlayerRepository;
import server.repo.QuizRepository;
import server.service.ChatService;
import server.service.CheckAnswerService;
import server.service.GameRecordService;
import server.service.GameRoomService;
import server.service.GameService;
import server.service.GameTimerService;
import server.service.GameWordService;
import server.service.RoleAssignmentService;
import server.service.RoundResultService;
import server.service.SubmissionValidator;

public class ServerMain {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        System.out.print("DB 주소(IP)를 입력해주세요.: ");
        String input = scanner.nextLine();
        DBManager.setUrl(input);

        Connection conn = DBManager.getConnection();
        if (conn == null) {
            System.out.println("DB 연결에 실패하여 서버를 종료합니다.");
            return;
        }
        DBManager.close(conn, null);
        System.out.println("DB 연결 완료!");

        QuizRepository quizRepository = new QuizRepository();
        
        GameWordService gameWordService =
                new GameWordService(quizRepository);

        RoleAssignmentService roleAssignmentService =
                new RoleAssignmentService();

        SubmissionValidator submissionValidator =
                new SubmissionValidator();

        GameTimerService gameTimerService =
                new GameTimerService();

        GameRoomService gameRoomService = new GameRoomService();
        PlayerRepository playerRepository = new PlayerRepository();
        GameRecordService gameRecordService = new GameRecordService(playerRepository);
        CheckAnswerService checkAnswerService = new CheckAnswerService();
        RoundResultService roundResultService = new RoundResultService(checkAnswerService, submissionValidator);
        
        ClientManager clientManager = new ClientManager();
        
        GameService gameService = new GameService(roleAssignmentService, 
        		gameWordService, submissionValidator, gameTimerService, 
        		clientManager, gameRecordService, roundResultService, gameRoomService);
        
        ChatService chatService = new ChatService(gameRoomService, clientManager);
        
        GameServer server = new GameServer(
                gameRoomService, gameService, chatService, 
                gameTimerService, clientManager);

        try {
            server.start();
        } catch (IOException e) {
            System.out.println("서버 실행 오류: " + e.getMessage());
        }
    }
}