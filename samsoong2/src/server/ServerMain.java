package server;

import java.io.IOException;

import server.network.GameServer;
import server.repo.PlayerRepository;
import server.repo.QuizRepository;
import server.service.GameRecordService;
import server.service.GameRoomService;
import server.service.GameTimerService;
import server.service.GameWordService;
import server.service.RoleAssignmentService;
import server.service.SubmissionValidator;

public class ServerMain {

    public static void main(String[] args) {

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
        
        GameServer server = new GameServer(
                roleAssignmentService,
                gameWordService,
                submissionValidator,
                gameTimerService,
                gameRoomService,
                gameRecordService
        );

        try {
            server.start();
        } catch (IOException e) {
            System.out.println("서버 실행 오류: " + e.getMessage());
        }
    }
}