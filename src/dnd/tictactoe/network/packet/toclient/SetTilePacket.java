package dnd.tictactoe.network.packet.toclient;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import dnd.tictactoe.listener.ListenerManager;
import dnd.tictactoe.logic.Board;
import dnd.tictactoe.logic.TileState;
import dnd.tictactoe.network.packet.Packet;

public class SetTilePacket extends Packet {

	private int xIndex;
	private int yIndex;
	// Send as an int
	private TileState state;
	
	public SetTilePacket() {
	}
	
	public SetTilePacket(int xIndex, int yIndex, TileState state) {
		this.xIndex = xIndex;
		this.yIndex = yIndex;
		this.state = state;
	}

	@Override
	protected void sendPacketData(DataOutputStream outputStream) throws IOException {
		outputStream.writeInt(xIndex);
		outputStream.writeInt(yIndex);
		outputStream.writeInt(state.ordinal());
	}

	@Override
	public void reconstructPacket(DataInputStream inputStream) throws IOException {
		xIndex = inputStream.readInt();
		yIndex = inputStream.readInt();
		int tileStateIndex = inputStream.readInt();
		state = TileState.values()[tileStateIndex];
	}

	@Override
	public void processPacket(Object... args) {
		// The first argument is the board
		Object arg1 = args[0];
		Board board = null;
		if (arg1 instanceof Board) {
			board = (Board) arg1;
		}

		board.getTile(xIndex, yIndex).setState(state);
		ListenerManager.getInstance().notifyNextTurn();
	}

	@Override
	public int getPacketId() {
		return 0;
	}

}
