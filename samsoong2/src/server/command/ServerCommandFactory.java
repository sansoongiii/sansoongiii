package server.command;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import common.MessageType;

public class ServerCommandFactory {

    private final Map<MessageType, ServerCommand> commands = new EnumMap<>(MessageType.class);
    
    public ServerCommandFactory() {

    	register(MessageType.CREATE_ROOM, (server, playerId, message) -> server.createRoom(playerId));

        register(MessageType.JOIN_ROOM,(server, playerId, message) -> 
        					server.joinRoom(playerId, message.getRoomCode()));

        register(MessageType.LEAVE_ROOM,(server, playerId, message) -> server.leaveRoom(playerId));

        register(MessageType.GET_CATEGORIES,(server, playerId, message) -> server.getCategories(playerId));

        register(MessageType.SELECT_CATEGORY,(server, playerId, message) ->
                        server.selectCategory(playerId, message.getCategory()));

        register(MessageType.START_GAME,(server, playerId, message) -> server.startGame(playerId));

        register(MessageType.SUBMIT_TEXT, (server, playerId, message) ->
                        server.handleGameRequest(playerId,message,
                        		(room, gameService) -> { 
                                    System.out.println("[설명 제출] 방: " + room.getRoomCode());
                        			gameService.submitText(room, playerId, message.getTextDescription());
                                }));

        register( MessageType.SUBMIT_DRAWING,(server, playerId, message) ->
                        server.handleGameRequest(playerId,message,
                                (room, gameService) -> {
                                    System.out.println("[그림 제출] 방: " + room.getRoomCode());
                                    gameService.submitDrawing(room, playerId, message.getDrawingData());
                                }));

        register( MessageType.SUBMIT_ANSWER, (server, playerId, message) ->
                        server.handleGameRequest( playerId, message,
                                (room, gameService) -> {
                                    System.out.println("[정답 제출] 방: " + room.getRoomCode());
                                	gameService.submitAnswer(room, playerId, message.getSubmittedAnswer());
                                }));

        register(MessageType.SAVE_TEXT_PROGRESS,(server, playerId, message) ->
                        server.handleGameRequest(playerId,message,
                                (room, gameService) ->
                                        gameService.saveTextProgress(room,playerId,message.getTextDescription())
                                ));

        register(MessageType.SAVE_DRAWING_PROGRESS, (server, playerId, message) -> 
        		        server.handleGameRequest(playerId, message,
                                (room, gameService) ->
                                        gameService.saveDrawingProgress(room,playerId,message.getDrawingData()
                                )));

        register(MessageType.SAVE_ANSWER_PROGRESS,(server, playerId, message) ->
                        server.handleGameRequest( playerId, message,
                                (room, gameService) ->
                                        gameService.saveAnswerProgress(room, playerId, message.getSubmittedAnswer())
                        ));
        register(MessageType.CHAT_MESSAGE,(server, playerId, message) -> server.handleChatMessage(playerId, message));

        register(MessageType.CONTINUE_RESPONSE,(server, playerId, message) ->
                        server.continueResponse(playerId, message));

        register(MessageType.RESTART_GAME,(server, playerId, message) -> server.restartGame(playerId));

        register(MessageType.GAME_FINISHED,(server, playerId, message) -> server.endGame(playerId));

        register(MessageType.DISCONNECT, new DisconnectCommand());
    }

    public void register(MessageType type, ServerCommand command) {
        commands.put(
                Objects.requireNonNull(type),
                Objects.requireNonNull(command)
        );
    }

    public ServerCommand create(MessageType type) {
        ServerCommand command = commands.get(type);

        if (command == null) {
            throw new IllegalArgumentException(
                    "등록되지 않은 서버 명령: " + type
            );
        }

        return command;
    }
}