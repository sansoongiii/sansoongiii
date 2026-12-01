package server.command;

import common.Message;
import server.network.GameServer;

public class DisconnectCommand implements ServerCommand {
	
	@Override
	public void execute(GameServer server, String playerId, Message message) {
		System.out.println("[종료 요청 처리] " + playerId);
		server.disconnectClient(playerId);
		
	}
}