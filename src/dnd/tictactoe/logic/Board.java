package dnd.tictactoe.logic;

import javax.swing.JOptionPane;

import dnd.tictactoe.listener.ListenerManager;
import dnd.tictactoe.listener.TurnListener;

public class Board implements TurnListener {

	public static final int ROW_NUMBER = 3;
	public static final int COLUMN_NUMBER = 3;

	private final Tile[][] tiles;
	private int currentX;
	private int currentY;

	public Board() {
		tiles = new Tile[ROW_NUMBER][COLUMN_NUMBER];
		currentX = 0;
		currentY = 0;
		ListenerManager.getInstance().registerTurnListener(this);
	}

	public void addTile(Tile tile) {
		tiles[currentX][currentY] = tile;

		if (++currentY == COLUMN_NUMBER) {
			currentY = 0;
			currentX += 1;
		}
	}

	public Tile getTile(int x, int y) {
		return tiles[x][y];
	}

	public void updateGame() {
		for (int i = 0; i < Board.ROW_NUMBER; i++) {
			for (int j = 0; j < Board.COLUMN_NUMBER; j++) {
				tiles[i][j].decreaseTtl();
			}
		}

		TileState state = checkForWin();
		if (state != TileState.EMPTY) {
			// Then it's a win!
			JOptionPane.showMessageDialog(null, String.format("The player %s has won!", state.toString()), "Won!",
					JOptionPane.INFORMATION_MESSAGE);
			System.exit(0);
		}
	}

	private TileState checkForWin() {
		// 8 win conditions : 3 lines, 3 columns and 2 diagonals
		// Check columns:
		for (int offset = 0; offset < ROW_NUMBER; offset++) {
			TileState state = tiles[offset][0].getState();
			if (state.equals(tiles[offset][1].getState()) && state.equals(tiles[offset][2].getState())) {
				return state;
			}
		}

		// Check lines:
		for (int offset = 0; offset < COLUMN_NUMBER; offset++) {
			TileState state = tiles[0][offset].getState();
			if (state.equals(tiles[1][offset].getState()) && state.equals(tiles[2][offset].getState())) {
				return state;
			}
		}

		// Check diagonals
		TileState state = tiles[0][0].getState();
		if (state.equals(tiles[1][1].getState()) && state.equals(tiles[2][2].getState())) {
			return state;
		}

		state = tiles[0][2].getState();
		if (state.equals(tiles[1][1].getState()) && state.equals(tiles[2][0].getState())) {
			return state;
		}

		return TileState.EMPTY;
	}

	@Override
	public void onNextTurn() {
		updateGame();
	}

	@Override
	public String toString() {
		String boardString = "";
		for (int i = 0; i < Board.ROW_NUMBER; i++) {
			for (int j = 0; j < Board.COLUMN_NUMBER; j++) {
				boardString += tiles[i][j].toString() + " ";
			}

			boardString += "\n";
		}
		return boardString;
	}

}
