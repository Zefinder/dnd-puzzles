package dnd.tictactoe.network.packet.toclient;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import dnd.tictactoe.listener.ListenerManager;
import dnd.tictactoe.network.TicTacToeClient;
import dnd.tictactoe.network.packet.Packet;

public class StartGamePacket extends Packet {

	private boolean isFirst;

	public StartGamePacket() {
	}

	public StartGamePacket(boolean isFirst) {
		this.isFirst = isFirst;
	}

	@Override
	protected void sendPacketData(DataOutputStream outputStream) throws IOException {
		outputStream.writeInt(isFirst ? 1 : 0);
	}

	@Override
	public void reconstructPacket(DataInputStream inputStream) throws IOException {
		isFirst = inputStream.readInt() == 1;
	}

	@Override
	public void processPacket(Object... args) {
		// Second argument is the client
		Object arg2 = args[1];
		TicTacToeClient client = null;
		if (arg2 instanceof TicTacToeClient) {
			client = (TicTacToeClient) arg2;
		}

		// Just notify
		ListenerManager.getInstance().notifyGameStarted(isFirst, client);
	}

	@Override
	public int getPacketId() {
		return 1;
	}

}
