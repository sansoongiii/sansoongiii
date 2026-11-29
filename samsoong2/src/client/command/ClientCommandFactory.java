package client.command;

import java.util.EnumMap;
import java.util.Map;

import common.MessageType;

public class ClientCommandFactory {

	private final Map<MessageType, ClientCommand> commands = new EnumMap<>(MessageType.class);

	public ClientCommandFactory() {
		register(MessageType.CONNECTED, (controller, message) -> controller.onConnected(message.getPlayerId()));

		register(MessageType.CATEGORY_LIST, (controller, message) -> controller.onCategoriesReceived(message));

		register(MessageType.ROOM_UPDATED, (controller, message) -> controller.onRoomUpdated(message));

		register(MessageType.PHASE_STARTED, (controller, message) -> controller.onPhaseStarted(message));

		register(MessageType.ROUND_RESULT, (controller, message) -> controller.onRoundResult(message));

		register(MessageType.GAME_FINISHED, (controller, message) -> controller.onGameFinished(message));

		register(MessageType.CHAT_RECEIVED, (controller, message) -> controller.onChatReceived(message));

		register(MessageType.CONTINUE_STATUS, (controller, message) -> controller.onContinueStatus(message));

		register(MessageType.ROOM_LEFT, (controller, message) -> controller.onRoomLeft(message));

		register(MessageType.GAME_ABORTED, (controller, message) -> controller.onGameAborted(message));

		register(MessageType.POST_GAME_OPTIONS, (controller, message) -> controller.onPostGameOptions(message));

		register(MessageType.WAITING_FOR_HOST, (controller, message) -> controller.onWaitingForHost(message));

		register(MessageType.ERROR, (controller, message) -> controller.onError(message));

		register(MessageType.TEST_MESSAGE,
				(controller, message) -> System.out.println("[통신 테스트] " + message.getNotice()));
	}

	public void register(MessageType type, ClientCommand command) {
		commands.put(type, command);
	}

	public ClientCommand create(MessageType type) {
		ClientCommand command = commands.get(type);

		if (command == null) {
			throw new IllegalArgumentException("등록되지 않은 서버 알림: " + type);
		}

		return command;
	}
}