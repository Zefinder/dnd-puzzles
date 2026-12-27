package dnd.beammaze.logic.tile;

import dnd.beammaze.logic.Tile;

public abstract class PipeTile extends Tile {

	public PipeTile(boolean north, boolean east, boolean south, boolean west, int initialRotation) {
		super(north, east, south, west, initialRotation, true);
	}

	@Override
	public void updateTile() {
		// If the tile has an input lit, then all available outputs will be lit
		if (this.isLitInput()) {
			// Output light except if it's closed or if input side
			setLitOutputUp(hasUpOpened() && !isLitInputUp());
			setLitOutputRight(hasRightOpened() && !isLitInputRight());
			setLitOutputDown(hasDownOpened() && !isLitInputDown());
			setLitOutputLeft(hasLeftOpened() && !isLitInputLeft());
		}
	}

}
