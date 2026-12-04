package server;

import java.io.IOException;
import java.util.Scanner; // [추가]

import server.db.DBManager; // [추가]
import server.network.ClientManager;
import server.network.GameServer;
import server.repo.PlayerRepository;
import server.repo.QuizRepository;
import server.service.chat.ChatService;
import server.service.game.GameService;
import server.service.game.GameWordService;
import server.service.game.SubmissionValidator;
import server.service.game.round.CheckAnswerService;
import server.service.game.round.RoleAssignmentService;
import server.service.game.round.RoundResultService;
import server.service.game.timer.GameTimerService;
import server.service.record.GameRecordService;
import server.service.room.GameRoomService;

public class ServerMain {

    public static void main(String[] args) {

        // DB URL 입력
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("DB 주소(IP)를 입력해주세요.: ");
            String input = scanner.nextLine();
            
            DBManager.setUrl(input);
            
            if (DBManager.testConnection()) {
                System.out.println("DB 연결 완료!");
                break;
            }
            System.out.println("다시 입력해주세요.\n");
        }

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