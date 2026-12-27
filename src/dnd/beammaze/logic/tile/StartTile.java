package dnd.beammaze.logic.tile;

import dnd.beammaze.logic.Tile;

/**
 * Start tile that cannot be rotated. It is always lit, which is cool!
 */
public class StartTile extends Tile {

	public StartTile(boolean north, boolean east, boolean south, boolean west, int initialRotation) {
		super(north, east, south, west, initialRotation, false);
	}

	@Override
	public void updateTile() {
		// This tile is always lit, so just lit the available sides
		setLitOutputUp(hasUpOpened());
		setLitOutputRight(hasRightOpened());
		setLitOutputDown(hasDownOpened());
		setLitOutputLeft(hasLeftOpened());
	}
	
	@Override
	public String getName() {
		return "start_tile";
	}
	
	@Override
	public boolean isLitOutput() {
		return true;
	}

}
