package dnd.tictactoe.logic;

import dnd.tictactoe.frame.TilePanel;

public class Tile {
	
	private static final int START_TTL = 7;
	
	private TilePanel tilePanel;

	private TileState state;
	private int ttl;
	
	public Tile(Board board) {
		resetState();
	}
	
	/**
	 * Sets the tile state, must be CROSS or CIRCLE!
	 * 
	 * @param state CROSS or CIRCLE
	 */
	public void setState(TileState state) {
		this.state = state;
		this.ttl = START_TTL;
		
		if (tilePanel != null) {			
			tilePanel.repaint();
		}
	}
	
	public TileState getState() {
		return state;
	}
	
	public void resetState() {
		this.state = TileState.EMPTY;
	}
	
	public int getTtl() {
		return ttl;
	}
	
	public void decreaseTtl() {
		if (ttl > 0) {
			ttl -= 1;
			
			if (ttl == 1) {
				if (tilePanel != null) {					
					tilePanel.repaint();
				}
			}
			
			if (ttl == 0) {
				resetState();
				
				if (tilePanel != null) {					
					tilePanel.repaint();
				}
			}
		}
	}
	
	public void setTilePanel(TilePanel tilePanel) {
		this.tilePanel = tilePanel;
	}
	
	@Override
	public String toString() {
		String tileString = "";
		switch (state) {
		case CIRCLE:
			tileString = "O";
			break;
		case CROSS:
			tileString = "X";
			break;
		case EMPTY:
			tileString = "/";
			break;
		}
		
		return tileString;
	}
}
