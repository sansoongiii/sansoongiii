package server.service.record;

import java.util.List;
import java.util.Objects;

import server.model.GameRoom;
import server.model.Player;
import server.repo.PlayerRepository;

public class GameRecordService {

    private final PlayerRepository playerRepository;

    public GameRecordService(PlayerRepository playerRepository) {
        this.playerRepository = Objects.requireNonNull(
            playerRepository,
            "PlayerRepository는 null일 수 없습니다."
        );
    }

    // 1라운드 시작 직전 초기 레코드 생성
    public void startGameRecord(GameRoom room, String category) {
        if (room == null) return;

        List<String> playerIds = extractPlayerIds(room);
        if (playerIds.isEmpty()) return;

        playerRepository.savePlayers(playerIds, room.getRoomCode(), category);
    }

    // 라운드 종료 시 정오답 및 라운드 수 업데이트
    public void recordRoundResult(GameRoom room, boolean isCorrect) {
        if (room == null) return;

        List<String> playerIds = extractPlayerIds(room);
        if (playerIds.isEmpty()) return;

        playerRepository.updateRoundResult(playerIds, isCorrect);
    }

    // 중도 퇴장/중단 시 방 코드 기준 기록 삭제
    public void deleteGameRecord(String roomCode) {
        if (roomCode == null || roomCode.isBlank()) return;

        playerRepository.deleteByRoomCode(roomCode);
    }

    private List<String> extractPlayerIds(GameRoom room) {
        return room.getPlayers().stream()
                .map(Player::getPlayerId)
                .toList();
    }
}