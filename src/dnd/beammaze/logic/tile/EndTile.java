package dnd.beammaze.logic.tile;

import dnd.beammaze.frame.EndTileListener;
import dnd.beammaze.logic.Tile;

public class EndTile extends Tile {

	private EndTileListener endTileListener;
	
	public EndTile(boolean north, boolean east, boolean south, boolean west, int initialRotation) {
		super(north, east, south, west, initialRotation, false);
	}
	
	/**
	 * Sets the listener to check for the board's completion
	 * 
	 * @param endTileListener the listener
	 */
	public void setEndTileListener(EndTileListener endTileListener) {
		this.endTileListener = endTileListener;
	}
	
	@Override
	public String getName() {
		return "end_tile1";
	}

	@Override
	public void updateTile() {
		// Tell the listener that this end tile has been updated
		endTileListener.onEndTileActivation();
	}

}
