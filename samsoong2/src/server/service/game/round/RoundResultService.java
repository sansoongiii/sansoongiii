package server.service.game.round;

import java.util.Objects;

import common.GamePhase;
import server.model.GameRoom;
import server.model.GameRound;
import server.model.RoundResult;
import server.service.game.CheckAnswerService;
import server.service.game.SubmissionValidator;

public class RoundResultService {
    private final CheckAnswerService checkAnswerService;
    private final SubmissionValidator submissionValidator;

    public RoundResultService(CheckAnswerService checkAnswerService, SubmissionValidator submissionValidator) {
        this.checkAnswerService = Objects.requireNonNull(
                checkAnswerService,
                "CheckAnswerService는 필수입니다."
        );
        this.submissionValidator = Objects.requireNonNull(
        		submissionValidator,
        		"SubmissongValidator는 필수입니다."
        		);
    }

    // 현재 라운드의 결과 생성
    public RoundResult createRoundResult(GameRoom room) {
        GameRound round = room.getCurrentRound();
        
        if (round == null) {
            throw new IllegalStateException(
                    "현재 진행 중인 라운드가 없습니다."
            );
        }
        
        submissionValidator.validatePhase(
                round,
                GamePhase.ROUND_RESULT.name()
        );

        boolean correct = checkAnswerService.checkAnswer(round, round.getSubmittedAnswer());

        return new RoundResult(
        		round.getRoundNumber(),
        		round.getAnswer(),
        		round.getTextDescription(),
        		round.getDrawingData(),
        		round.getSubmittedAnswer(),
        		correct
        );
    }

}