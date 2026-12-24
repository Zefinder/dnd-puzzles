package dnd.tictactoe.network.packet.toserver;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import dnd.tictactoe.logic.Board;
import dnd.tictactoe.logic.Tile;
import dnd.tictactoe.logic.TileState;
import dnd.tictactoe.network.TicTacToeClient;
import dnd.tictactoe.network.packet.Packet;
import dnd.tictactoe.network.packet.toclient.SetTilePacket;

public class AskSetTilePacket extends Packet {

	private int xIndex;
	private int yIndex;

	public AskSetTilePacket() {
	}

	public AskSetTilePacket(int xIndex, int yIndex) {
		this.xIndex = xIndex;
		this.yIndex = yIndex;
	}

	@Override
	protected void sendPacketData(DataOutputStream outputStream) throws IOException {
		outputStream.writeInt(xIndex);
		outputStream.writeInt(yIndex);
	}

	@Override
	public void reconstructPacket(DataInputStream inputStream) throws IOException {
		xIndex = inputStream.readInt();
		yIndex = inputStream.readInt();
	}

	@Override
	public void processPacket(Object... args) {
		// The first argument is the server board
		Object arg1 = args[0];
		Board board = null;
		if (arg1 instanceof Board) {
			board = (Board) arg1;
		}

		// The second and third arguments are clients
		Object arg2 = args[1];
		TicTacToeClient client1 = null;
		if (arg2 instanceof TicTacToeClient) {
			client1 = (TicTacToeClient) arg2;
		}
		
		Object arg3 = args[2];
		TicTacToeClient client2 = null;
		if (arg3 instanceof TicTacToeClient) {
			client2 = (TicTacToeClient) arg3;
		}
		
		// The last argument is the tile state
		Object arg4 = args[3];
		TileState state = null;
		if (arg4 instanceof TileState) {
			state = (TileState) arg4;
		}

		System.out.println("RECEIVED " + this.toString());

		Tile tile = board.getTile(xIndex, yIndex);
		if (tile.getState() == TileState.EMPTY) {
			System.out.println(String.format("Placing tile at [%d,%d]!", xIndex, yIndex));
			tile.setState(state);
			
			// Send to clients
			Packet packet = new SetTilePacket(xIndex, yIndex, state);
			try {
				client1.sendPacket(packet);
				client2.sendPacket(packet);
			} catch (IOException e) {
				e.printStackTrace();
			}
		} else {
			System.err.println("[SERVER] - ALREADY SOMETHING HERE!");
		}

	}

	@Override
	public int getPacketId() {
		return 100;
	}

	@Override
	public String toString() {
		return String.format("AskSetTilePacket[xIndex=%d,yIndex=%d]", xIndex, yIndex);
	}

}
