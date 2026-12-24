package dnd.tictactoe.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.Socket;
import java.net.UnknownHostException;

import javax.swing.JOptionPane;

import dnd.tictactoe.logic.Board;
import dnd.tictactoe.network.packet.Packet;
import dnd.tictactoe.network.packet.PacketManager;

public class TicTacToeClient {

	private Socket socket;
	private DataInputStream inputStream;
	private DataOutputStream outputStream;

	private TicTacToeClient(String address, int port) throws UnknownHostException, IOException {
		this(new Socket(address, port));
	}

	public TicTacToeClient(Socket socket) throws IOException {
		inputStream = new DataInputStream(socket.getInputStream());
		outputStream = new DataOutputStream(socket.getOutputStream());
	}

	public void closeConnection() throws IOException {
		socket.close();
	}

	public void sendPacket(Packet packet) throws IOException {
		packet.sendPacket(this.outputStream);
	}

	/**
	 * This function is blocking!
	 * 
	 * @return the sent packet
	 * @throws IOException
	 */
	public Packet getPacket() throws IOException {
		int packetIdentifier = inputStream.readInt();
		Packet packet = null;
		try {
			packet = PacketManager.getInstance().getPacket(packetIdentifier);
		} catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException
				| NoSuchMethodException | SecurityException e) {
			e.printStackTrace();
		}

		packet.reconstructPacket(this.inputStream);
		return packet;
	}

	public static TicTacToeClient createClient(String address, int port, Board board)
			throws UnknownHostException, IOException {
		TicTacToeClient client = new TicTacToeClient(address, port);
		Thread clientThread = new Thread(new ClientReceiveRoutine(client, board), "Client receive routine");
		clientThread.start();

		return client;
	}

	private static class ClientReceiveRoutine implements Runnable {

		private TicTacToeClient client;
		private Board board;

		public ClientReceiveRoutine(TicTacToeClient client, Board board) {
			this.client = client;
			this.board = board;
		}

		@Override
		public void run() {
			while (true) {
				// Endlessly waits for a new packet
				try {
					Packet packet = client.getPacket();
					packet.processPacket(board, client);
				} catch (IOException e) {
					System.err.println("Remote client closed connexion, closing...");
					JOptionPane.showMessageDialog(null, "Other player disconnected, cancelling game...", "Error",
							JOptionPane.ERROR_MESSAGE);
					System.exit(1);
					break;
				}
			}
		}

	}

}
