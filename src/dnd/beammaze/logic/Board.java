package dnd.beammaze.logic;

import java.util.ArrayList;
import java.util.List;

import dnd.beammaze.frame.BeamLighter;
import dnd.beammaze.frame.EndTileListener;
import dnd.beammaze.logic.tile.EndTile;
import dnd.beammaze.logic.tile.StartTile;

public class Board {

	private int width;
	private int height;

	private int currentX;
	private int currentY;

	private Tile startTile;
	private List<EndTile> endTiles;

	private final Tile[][] board;

	public Board(int width, int height) {
		this.width = width;
		this.height = height;

		this.currentX = 0;
		this.currentY = 0;

		// Creating the board
		this.board = new Tile[height][width];

		// Create list of end tiles
		this.endTiles = new ArrayList<EndTile>();
	}

	/**
	 * Adds the tile to the next position. If it is a start tile, it will be
	 * automatically added. But there must be only one start tile! Else weird
	 * behavior
	 * 
	 * @param tile
	 * @return the same board updated but used to stack operations
	 */
	public Board addTile(Tile tile) {
		board[currentY][currentX] = tile;
		// We add neighbours when we add a tile
		// We add a tile from left to right, up to down, so we only have to add
		// neighbours to the left and up
		if (currentY != 0) {
			// We add the neighbour in the left hand side
			tile.setNeighbour(board[currentY - 1][currentX], Side.UP);
			board[currentY - 1][currentX].setNeighbour(tile, Side.DOWN);
		}

		if (currentX != 0) {
			// We add the neighbour at the top
			tile.setNeighbour(board[currentY][currentX - 1], Side.LEFT);
			board[currentY][currentX - 1].setNeighbour(tile, Side.RIGHT);
		}

		if (++currentX == width) {
			currentY += 1;
			currentX = 0;
		}

		if (tile instanceof StartTile && startTile == null) {
			startTile = tile;
		}

		if (tile instanceof EndTile) {
			endTiles.add((EndTile) tile);
		}

		return this;
	}

	/**
	 * Updates the start tile, it's the only starting point!
	 */
	public void initBoard() {
		BeamLighter.getInstance().launchBeam(startTile);
	}

	public boolean isBoardCompleted() {
		boolean completed = true;
		for (Tile endTile : endTiles) {
			// If one is false then not completed!
			completed &= endTile.isLitInput();
		}

		return completed;
	}

	/**
	 * Sets the end tile listener to all end tiles in the board. Do this when no
	 * other tiles need to be added...
	 * 
	 * @param endTileListener the listener to register
	 */
	public void setEndTileListener(EndTileListener endTileListener) {
		endTiles.forEach(endTile -> endTile.setEndTileListener(endTileListener));
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	@Override
	public String toString() {
		String str = "";
		for (Tile[] tileLine : board) {

			for (Tile tile : tileLine) {
				str += tile.toString() + "\n";
			}

			str += "-----------------------------\n";
		}

		return str;
	}

}
