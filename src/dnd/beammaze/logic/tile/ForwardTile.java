package dnd.beammaze.logic.tile;

import dnd.beammaze.logic.Side;
import dnd.beammaze.logic.Tile;

public class ForwardTile extends Tile {

	private boolean isRotating;

	public ForwardTile(boolean north, boolean east, boolean south, boolean west, int initialRotation) {
		super(north, east, south, west, initialRotation, true);
		isRotating = false;
	}

	@Override
	public void resetTile() {
		// If tile is rotating, then call the reset from super class
		if (isRotating) {
			super.resetTile();
		} else {
			// Else we check where the reset comes from: input to true but output of tile is
			// false
			Tile[] openNeighbours = getNeighbourTiles();
			if (isLitInputUp() && openNeighbours[Side.UP.ordinal()] != null
					&& !openNeighbours[Side.UP.ordinal()].isLitOutputDown()) {
				setLitOutputDown(false);
				setLitInputUp(false);

				if (openNeighbours[Side.DOWN.ordinal()] != null && openNeighbours[Side.DOWN.ordinal()].isLitInputUp()) {
					openNeighbours[Side.DOWN.ordinal()].resetTile();
				}
			}

			if (isLitInputRight() && openNeighbours[Side.RIGHT.ordinal()] != null
					&& !openNeighbours[Side.RIGHT.ordinal()].isLitOutputLeft()) {
				setLitOutputLeft(false);
				setLitInputRight(false);

				if (openNeighbours[Side.LEFT.ordinal()] != null
						&& openNeighbours[Side.LEFT.ordinal()].isLitInputRight()) {
					openNeighbours[Side.LEFT.ordinal()].resetTile();
				}
			}

			if (isLitInputDown() && openNeighbours[Side.DOWN.ordinal()] != null
					&& !openNeighbours[Side.DOWN.ordinal()].isLitOutputUp()) {
				setLitOutputUp(false);
				setLitInputDown(false);

				if (openNeighbours[Side.UP.ordinal()] != null && openNeighbours[Side.UP.ordinal()].isLitInputDown()) {
					openNeighbours[Side.UP.ordinal()].resetTile();
				}
			}

			if (isLitInputLeft() && openNeighbours[Side.LEFT.ordinal()] != null
					&& !openNeighbours[Side.LEFT.ordinal()].isLitOutputRight()) {
				setLitOutputRight(false);
				setLitInputLeft(false);

				if (openNeighbours[Side.RIGHT.ordinal()] != null
						&& openNeighbours[Side.RIGHT.ordinal()].isLitInputLeft()) {
					openNeighbours[Side.RIGHT.ordinal()].resetTile();
				}
			}
		}

		tilePanel.updatePanel();
	}

	@Override
	protected void updateTile() {
		// If the tile has an input lit, then output ONLY the opposite side
		if (this.isLitInput()) {
			setLitOutputUp(hasUpOpened() && !isLitInputUp() && isLitInputDown());
			setLitOutputRight(hasRightOpened() && !isLitInputRight() && isLitInputLeft());
			setLitOutputDown(hasDownOpened() && !isLitInputDown() && isLitInputUp());
			setLitOutputLeft(hasLeftOpened() && !isLitInputLeft() && isLitInputRight());
		}
	}

	@Override
	public void rotate() {
		isRotating = true;
		super.rotate();
		isRotating = false;
	}
}
