package client;

import java.io.IOException;
import java.util.Scanner;

import client.controller.ConnectionController;
import client.controller.GameController;
import client.controller.ViewController;
import client.network.GameClient;

public class ClientMain {

	public static void main(String[] args) {

		GameController gameController = new GameController();
		GameClient client = new GameClient(gameController);

		ConnectionController connectionController = new ConnectionController(client);
		gameController.setConnectionController(connectionController);
		
		ViewController viewController = new ViewController(client, connectionController, gameController);

		gameController.setViewController(viewController);

		Scanner scanner = new Scanner(System.in);
		System.out.print("서버 IP를 입력해주세요.: ");
		String serverIp = scanner.nextLine().trim();
		if (serverIp.isEmpty()) {
			serverIp = "10.240.112.239";
		}

		try {
<<<<<<< Updated upstream
			client.connect("127.0.0.1");
=======
			client.connect(serverIp);
			System.out.println("서버 연결 완료!");
>>>>>>> Stashed changes

			if (!viewController.initGui()) {
				client.close();
				return;
			}

			client.startReceiving();

		} catch (IOException e) {
			System.out.println("연결 또는 입출력 오류: " + e.getMessage());

			client.close();
			viewController.closeGui();
		}
	}

}
