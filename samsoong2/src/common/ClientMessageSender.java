package common;

import java.io.IOException;

public interface ClientMessageSender {
	void send(Message message) throws IOException;
}
