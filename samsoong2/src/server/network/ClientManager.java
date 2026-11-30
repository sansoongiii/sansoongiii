package server.network;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Handler;

import common.GameMessageSender;
import common.Message;

public class ClientManager implements GameMessageSender{
	
	private final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();
	
	public void register(String playerId, ClientHandler handler) {
		clients.put(playerId, handler);
	}
	
	public boolean unregister(String playerId) {
		return clients.remove(playerId) != null;
	}

	@Override
	public void sendTo(String playerId, Message message) {
		ClientHandler handler = clients.get(playerId);
		
		if(handler == null) {
			System.out.println("전송 대상이 없습니다: " + playerId);
			return;
		}
		
		handler.send(message);
	}

	@Override
	public void sendToPlayers(Iterable<String> playerIds, Message message) {

		for (String playerId : playerIds) {
			sendTo(playerId, message);
		}
	}
	
	public void closeAll() {
		for (ClientHandler handler : new ArrayList<> (clients.values())) {
			handler.close();
		}
	}
	
	public void closeClient(String playerId) {
	    ClientHandler handler = clients.get(playerId);

	    if (handler != null) {
	        handler.close();
	    }
	}
	

}
