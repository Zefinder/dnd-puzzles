package dnd.beammaze.logic.tile;

import dnd.beammaze.logic.Side;
import dnd.beammaze.logic.Tile;

public class SideTile extends Tile {

	private boolean isRotating = false;
	private boolean alreadyLit = false;

	public SideTile(boolean north, boolean east, boolean south, boolean west, int initialRotation) {
		super(north, east, south, west, initialRotation, true);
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
				setLitOutputRight(false);
				setLitOutputLeft(false);
				setLitInputUp(false);
				
				if (openNeighbours[Side.LEFT.ordinal()] != null
						&& openNeighbours[Side.LEFT.ordinal()].isLitInputRight()) {
					openNeighbours[Side.LEFT.ordinal()].resetTile();
				}

				if (openNeighbours[Side.RIGHT.ordinal()] != null
						&& openNeighbours[Side.RIGHT.ordinal()].isLitInputLeft()) {
					openNeighbours[Side.RIGHT.ordinal()].resetTile();
				}
			}

			if (isLitInputRight() && openNeighbours[Side.RIGHT.ordinal()] != null
					&& !openNeighbours[Side.RIGHT.ordinal()].isLitOutputLeft()) {
				setLitOutputUp(false);
				setLitOutputDown(false);
				setLitInputRight(false);

				if (openNeighbours[Side.UP.ordinal()] != null && openNeighbours[Side.UP.ordinal()].isLitInputDown()) {
					openNeighbours[Side.UP.ordinal()].resetTile();
				}

				if (openNeighbours[Side.DOWN.ordinal()] != null && openNeighbours[Side.DOWN.ordinal()].isLitInputUp()) {
					openNeighbours[Side.DOWN.ordinal()].resetTile();
				}
			}

			if (isLitInputDown() && openNeighbours[Side.DOWN.ordinal()] != null
					&& !openNeighbours[Side.DOWN.ordinal()].isLitOutputUp()) {
				setLitOutputRight(false);
				setLitOutputLeft(false);
				setLitInputDown(false);
				
				if (openNeighbours[Side.LEFT.ordinal()] != null
						&& openNeighbours[Side.LEFT.ordinal()].isLitInputRight()) {
					openNeighbours[Side.LEFT.ordinal()].resetTile();
				}

				if (openNeighbours[Side.RIGHT.ordinal()] != null
						&& openNeighbours[Side.RIGHT.ordinal()].isLitInputLeft()) {
					openNeighbours[Side.RIGHT.ordinal()].resetTile();
				}
			}

			if (isLitInputLeft() && openNeighbours[Side.LEFT.ordinal()] != null
					&& !openNeighbours[Side.LEFT.ordinal()].isLitOutputRight()) {
				setLitOutputUp(false);
				setLitOutputDown(false);
				setLitInputLeft(false);
				
				if (openNeighbours[Side.UP.ordinal()] != null && openNeighbours[Side.UP.ordinal()].isLitInputDown()) {
					openNeighbours[Side.UP.ordinal()].resetTile();
				}

				if (openNeighbours[Side.DOWN.ordinal()] != null && openNeighbours[Side.DOWN.ordinal()].isLitInputUp()) {
					openNeighbours[Side.DOWN.ordinal()].resetTile();
				}
			}
		}

		alreadyLit = isLitOutput();
		tilePanel.updatePanel();
	}

	@Override
	public void update() {
		if (!alreadyLit) {
			super.update();
		}
	}

	@Override
	public String getName() {
		return "empty_tile";
	}
	
	@Override
	protected void updateTile() {
		// Light left and right of input
		// Do not update if there is already an output
		if (this.isLitInput() && !alreadyLit) {
			setLitOutputUp(hasUpOpened() && !isLitInputUp() && (isLitInputLeft() || isLitInputRight()));
			setLitOutputRight(hasRightOpened() && !isLitInputRight() && (isLitInputUp() || isLitInputDown()));
			setLitOutputDown(hasDownOpened() && !isLitInputDown() && (isLitInputLeft() || isLitInputRight()));
			setLitOutputLeft(hasLeftOpened() && !isLitInputLeft() && (isLitInputUp() || isLitInputDown()));
			alreadyLit = this.isLitOutput();
		}
	}

	@Override
	public void rotate() {
		isRotating = true;
		super.rotate();
		isRotating = false;
	}
}
