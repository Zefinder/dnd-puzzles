package dnd.fliptiles.logic;

import dnd.fliptiles.frame.TileFlipListener;
import dnd.fliptiles.frame.TilePanel;

public class Tile {

	// Restricted to 0 and 1
	private int state;
	
	private int neighbourIndex = 0;
	private Tile[] neighbourTiles;
	
	private TilePanel tilePanel;
	private TileFlipListener tileFlipListener;
	
	/**
	 * A tile is the simple component in the game. It has two states: not lit (0) or
	 * lit (1). When a tile gets activated, its state swaps and the state of ALL its
	 * neighbours also swaps (a whole 3x3 square swap state). If the wall needs to
	 * swap state, nothing happens. To each tile is associated a panel
	 */
	public Tile(int state) {
		this.state = state & 0b1;
		// It's a 3x3 square, so 9 tiles (8 + this one)
		neighbourTiles = new Tile[8];
	}
	
	private void swapState() {
		state = 1 - state;
		
		// Notify the panel
		tilePanel.updatePanel();
	}

	public void enableTile() {
		swapState();
		for (Tile tile : neighbourTiles) {
			if (tile != null) {
				tile.swapState();
			}
		}
		
		tileFlipListener.onTileFlip();
	}
	
	public void addNeighbour(Tile tile) {
		neighbourTiles[neighbourIndex++] = tile;
	}
	
	public void setTilePanel(TilePanel tilePanel) {
		this.tilePanel = tilePanel;
	}
	
	public int getState() {
		return state;
	}
	
	public boolean isLit() {
		return state == 1;
	}
	
	public void setTileFlipListener(TileFlipListener listener) {
		tileFlipListener = listener;
	}
	
	@Override
	public String toString() {
		return String.format("%d", state);
	}
}
