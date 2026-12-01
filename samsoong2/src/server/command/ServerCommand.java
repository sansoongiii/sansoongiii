package server.command;

import common.Message;
import server.network.GameServer;

public interface ServerCommand {

    void execute(GameServer server, String playerId, Message message);
}
