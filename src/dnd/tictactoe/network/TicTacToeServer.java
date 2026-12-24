package dnd.tictactoe.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

import dnd.tictactoe.logic.Board;
import dnd.tictactoe.logic.Tile;
import dnd.tictactoe.logic.TileState;
import dnd.tictactoe.network.packet.Packet;
import dnd.tictactoe.network.packet.toclient.StartGamePacket;

public class TicTacToeServer {

	private final ServerSocket server;
	private Board board;

	/**
	 * Starts a new Tictactoe server. Fails if a server already exists on that port
	 * 
	 * @throws IOException
	 * @throws UnknownHostException
	 */
	public TicTacToeServer(int port) throws UnknownHostException, IOException {
		server = new ServerSocket(port);
	}

	public void launchServer() {
		// Create server board for reference
		board = new Board();
		for (int i = 0; i < Board.ROW_NUMBER; i++) {
			for (int j = 0; j < Board.COLUMN_NUMBER; j++) {
				Tile tile = new Tile(board);
				board.addTile(tile);
			}
		}

		// Creates thread
		Thread serverThread = new Thread(new ServerRoutine(server, board), "Server Thread");
		serverThread.start();
	}

	private static class ServerRoutine implements Runnable {

		private static final int MAX_CLIENTS = 2;

		private ServerSocket server;
		private Board board;
		private int clientIndex;
		private TicTacToeClient client1;
		private TicTacToeClient client2;

		public ServerRoutine(ServerSocket server, Board board) {
			this.server = server;
			this.board = board;
			this.clientIndex = 0;
		}

		@Override
		public void run() {
			TicTacToeClient[] clients = new TicTacToeClient[MAX_CLIENTS];
			while (clientIndex < MAX_CLIENTS) {
				try {
					// Accept new client
					Socket clientSocket = server.accept();
					TicTacToeClient client = new TicTacToeClient(clientSocket);
					clients[clientIndex++] = client;
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			
			client1 = clients[0];
			client2 = clients[1];
			// Create new client thread
			Thread clientThread1 = new Thread(new ClientRoutineInServer(client1, client2, board, TileState.CIRCLE),
					String.format("ClientThreadInServer%d", 1));
			Thread clientThread2 = new Thread(new ClientRoutineInServer(client2, client1, board, TileState.CROSS),
					String.format("ClientThreadInServer%d", 2));
			clientThread1.start();
			clientThread2.start();
			
			// Send the start packet with the starting client
			try {
				client1.sendPacket(new StartGamePacket(true));
				client2.sendPacket(new StartGamePacket(false));
			} catch (IOException e) {
				e.printStackTrace();
			}

			System.out.println("[SERVER] - Max clients reached, closing server socket...");
		}
	}

	private static class ClientRoutineInServer implements Runnable {

		private TicTacToeClient client;
		private TicTacToeClient otherClient;
		private TileState clientTileState;
		private Board board;

		public ClientRoutineInServer(TicTacToeClient client, TicTacToeClient otherClient, Board board, TileState clientTileState) {
			this.client = client;
			this.otherClient = otherClient;
			this.board = board;
			this.clientTileState = clientTileState;
		}

		@Override
		public void run() {
			while (true) {
				try {
					Packet packet = client.getPacket();
					packet.processPacket(board, client, otherClient, clientTileState);
				} catch (IOException e) {
					System.err.println("[SERVER] - Remote client closed connexion, closing...");
					break;
				}
			}
		}

	}

}
