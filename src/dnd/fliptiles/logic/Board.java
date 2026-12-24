package dnd.fliptiles.logic;

import dnd.fliptiles.frame.TileFlipListener;

public class Board {

	private int rowIndex = 0;
	private int columnIndex = 0;
	private final Tile[][] tileBoard;

	/**
	 * Creates a board with the specified number of rows and columns
	 * 
	 * @param row    the number of rows
	 * @param column the number of columns
	 */
	public Board(int row, int column) {
		tileBoard = new Tile[row][column];
	}

	/**
	 * Creates a board with the specified tiles assuming that no neighbours were
	 * added to tiles
	 * 
	 * @param tiles the tiles that constitute the board
	 */
	public Board(Tile[][] tiles) {
		this(tiles.length, tiles[0].length);
		
		for (Tile[] row : tiles) {
			for (Tile tile : row) {
				addTile(tile);
			}
		}
	}

	public void addTile(Tile tile) {
		tileBoard[rowIndex][columnIndex] = tile;

		// Because we add left to right, up to bottom, the tile to the right and to the
		// bottom will always be null... Only add to the top and left!
		int upNeighbourIndex = rowIndex - 1;
		int leftNeighbourIndex = columnIndex - 1;
		int rightNeighbourIndex = columnIndex + 1;

		if (upNeighbourIndex >= 0) {
			// Add all top neighbours
			tile.addNeighbour(tileBoard[upNeighbourIndex][columnIndex]);
			tileBoard[upNeighbourIndex][columnIndex].addNeighbour(tile);

			if (leftNeighbourIndex >= 0) {
				tile.addNeighbour(tileBoard[upNeighbourIndex][leftNeighbourIndex]);
				tileBoard[upNeighbourIndex][leftNeighbourIndex].addNeighbour(tile);
			}

			// Right index can never be 0
			if (rightNeighbourIndex > 0 && rightNeighbourIndex < tileBoard[rowIndex].length) {
				tile.addNeighbour(tileBoard[upNeighbourIndex][rightNeighbourIndex]);
				tileBoard[upNeighbourIndex][rightNeighbourIndex].addNeighbour(tile);
			}
		}

		if (leftNeighbourIndex >= 0) {
			// Add left neighbours
			tile.addNeighbour(tileBoard[rowIndex][leftNeighbourIndex]);
			tileBoard[rowIndex][leftNeighbourIndex].addNeighbour(tile);
		}

		// If column overflow, then change row
		if (++columnIndex == tileBoard[rowIndex].length) {
			rowIndex += 1;
			columnIndex = 0;
		}
	}
	
	public void setTileFlipListener(TileFlipListener listener) {
		for (Tile[] row : tileBoard) {
			for (Tile tile : row) {
				tile.setTileFlipListener(listener);
			}
		}
	}
	
	public boolean isBoardComplete() {
		boolean completed = true;
		
		for (Tile[] row : tileBoard) {
			for (Tile tile : row) {
				completed &= tile.isLit();
			}
		}
		
		return completed;
	}

	@Override
	public String toString() {
		String str = "";
		for (Tile[] row : tileBoard) {
			for (Tile tile : row) {
				str += String.format("%s ", tile);
			}

			str += "\n";
		}

		return str;
	}

}
