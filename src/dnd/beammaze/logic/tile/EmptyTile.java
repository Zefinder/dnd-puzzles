package dnd.beammaze.logic.tile;

import dnd.beammaze.logic.Tile;

/**
 * This tile is just no in no out, to use as a wall
 */
public class EmptyTile extends Tile {

	public EmptyTile() {
		super(false, false, false, false, 0, false);
	}
	
	@Override
	public String getName() {
		return "empty_tile";
	}

	@Override
	public void updateTile() {
		// It's an empty tile, there is nothing to update... The function will never be
		// called anyways
	}

}
