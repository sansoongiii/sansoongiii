package server.service.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import common.GameMessageSender;
import common.GamePhase;
import common.Message;
import common.MessageType;
import server.model.GameRoom;
import server.model.GameRound;
import server.model.Player;
import server.service.room.GameRoomService;

public class ChatService {

    private final GameRoomService gameRoomService;
    private final GameMessageSender messageSender;

    public ChatService(
            GameRoomService gameRoomService,
            GameMessageSender messageSender) {

        this.gameRoomService =
                Objects.requireNonNull(gameRoomService);
        this.messageSender =
                Objects.requireNonNull(messageSender);
    }

    public void handleChatMessage(String playerId, Message message) {
        GameRoom room = gameRoomService.findRoomByPlayerId(playerId);

        if (room == null) {
            sendError(playerId, "NOT_IN_ROOM", "참여 중인 방이 없습니다.");
            return;
        }

        GameRound round = room.getCurrentRound();

        if (round == null
                || !GamePhase.ROUND_RESULT.name().equals(room.getPhase())) {
            sendError(
                    playerId,
                    "INVALID_PHASE",
                    "결과 화면에서만 채팅할 수 있습니다."
            );
            return;
        }

        String content = message.getChatContent();

        if (content == null || content.isBlank()) {
            return;
        }

        if (content.length() > 100) {
            sendError(
                    playerId,
                    "CHAT_TOO_LONG",
                    "채팅은 100자 이하로 입력해 주세요."
            );
            return;
        }

        Message response = new Message();
        response.setType(MessageType.CHAT_RECEIVED);
        response.setPlayerId(playerId);
        response.setChatContent(content.trim());
        response.setRoundNumber(round.getRoundNumber());

        List<String> playerIds = new ArrayList<>();

        for (Player player : room.getPlayers()) {
            playerIds.add(player.getPlayerId());
        }

        messageSender.sendToPlayers(playerIds, response);

        System.out.println(
                "[채팅] 방: " + room.getRoomCode()
                        + " / 참가자: " + playerId
                        + " / 내용: " + content
        );
    }

    private void sendError(
            String playerId,
            String errorCode,
            String notice) {

        Message response = new Message();
        response.setType(MessageType.ERROR);
        response.setErrorCode(errorCode);
        response.setNotice(notice);

        messageSender.sendTo(playerId, response);
    }
}