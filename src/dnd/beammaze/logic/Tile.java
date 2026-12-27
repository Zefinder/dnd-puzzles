package dnd.beammaze.logic;

import dnd.beammaze.frame.panel.TilePanel;

/**
 * Not complicated to understand, a tile is a square that can either throw a
 * beam, transfer a beam, do nothing or receive a beam (final)
 */
public abstract class Tile {

	private boolean up;
	private boolean right;
	private boolean down;
	private boolean left;

	private int rotation;

	private boolean canRotate;

	private boolean isLitOutputUp;
	private boolean isLitOutputRight;
	private boolean isLitOutputDown;
	private boolean isLitOutputLeft;

	private boolean isLitInputUp;
	private boolean isLitInputRight;
	private boolean isLitInputDown;
	private boolean isLitInputLeft;

	private final Tile[] neighbourTiles;

	protected TilePanel tilePanel;

	/**
	 * We consider that each open space in a tile can input or output a beam. The
	 * hole is at the center of the side. There are 4 sides: up, right, down and
	 * left. Choose the one to open.
	 */
	public Tile(boolean north, boolean east, boolean south, boolean west, int rotation, boolean canRotate) {
		this.up = north;
		this.right = east;
		this.down = south;
		this.left = west;

		this.rotation = rotation;

		this.canRotate = canRotate;

		// A square has 4 sides
		neighbourTiles = new Tile[4];
	}

	/**
	 * Sets the tile panel
	 */
	public void setTilePanel(TilePanel tilePanel) {
		this.tilePanel = tilePanel;
	}

	/**
	 * Reset this tile (input and outputs) and all its lit output neighbours (no
	 * need to reset input neighbours!). This is called when this tile has been
	 * rotated OR when it is the neighbour of a rotated tile
	 */
	public void resetTile() {
		// Reset all input
		this.isLitInputUp = false;
		this.isLitInputRight = false;
		this.isLitInputDown = false;
		this.isLitInputLeft = false;

		// Check if there is a neighbour AND it is opened
		boolean hasUpNeighbour = neighbourTiles[Side.UP.ordinal()] != null;
		boolean hasRightNeighbour = neighbourTiles[Side.RIGHT.ordinal()] != null;
		boolean hasDownNeighbour = neighbourTiles[Side.DOWN.ordinal()] != null;
		boolean hasLeftNeighbour = neighbourTiles[Side.LEFT.ordinal()] != null;

		// Variables to remember which side is not lit BUT available
		boolean isOpenedUp = hasUpNeighbour && neighbourTiles[Side.UP.ordinal()].hasDownOpened();
		boolean isOpenedRight = hasRightNeighbour && neighbourTiles[Side.RIGHT.ordinal()].hasLeftOpened();
		boolean isOpenedDown = hasDownNeighbour && neighbourTiles[Side.DOWN.ordinal()].hasUpOpened();
		boolean isOpenedLeft = hasLeftNeighbour && neighbourTiles[Side.LEFT.ordinal()].hasRightOpened();

		// If is opened side and output then reset it
		if (up && isOpenedUp && this.isLitOutputUp) {
			this.isLitOutputUp = false;
			neighbourTiles[Side.UP.ordinal()].resetTile();
		}

		if (right && isOpenedRight && this.isLitOutputRight) {
			this.isLitOutputRight = false;
			neighbourTiles[Side.RIGHT.ordinal()].resetTile();
		}

		if (down && isOpenedDown && this.isLitOutputDown) {
			this.isLitOutputDown = false;
			neighbourTiles[Side.DOWN.ordinal()].resetTile();
		}

		if (left && isOpenedLeft && this.isLitOutputLeft) {
			this.isLitOutputLeft = false;
			neighbourTiles[Side.LEFT.ordinal()].resetTile();
		}

		// Reset ones that couldn't be reset because lead to empty
		this.isLitOutputUp = false;
		this.isLitOutputRight = false;
		this.isLitOutputDown = false;
		this.isLitOutputLeft = false;

		tilePanel.updatePanel();
	}

	/**
	 * Update function, will call {@link #updateTile()} to update after checking if
	 * sides are lit
	 */
	public void update() {
		this.isLitInputUp = false;
		this.isLitInputRight = false;
		this.isLitInputDown = false;
		this.isLitInputLeft = false;

		this.isLitOutputUp = false;
		this.isLitOutputRight = false;
		this.isLitOutputDown = false;
		this.isLitOutputLeft = false;

		Tile[] openNeighbours = getOpenNeighbourTiles();

		// We check for each side if there is a connection
		Tile neighbourTile;
		if ((neighbourTile = openNeighbours[Side.UP.ordinal()]) != null) {
			this.isLitInputUp = neighbourTile.isLitOutputDown;
		}

		if ((neighbourTile = openNeighbours[Side.RIGHT.ordinal()]) != null) {
			this.isLitInputRight = neighbourTile.isLitOutputLeft;
		}

		if ((neighbourTile = openNeighbours[Side.DOWN.ordinal()]) != null) {
			this.isLitInputDown = neighbourTile.isLitOutputUp;
		}

		if ((neighbourTile = openNeighbours[Side.LEFT.ordinal()]) != null) {
			this.isLitInputLeft = neighbourTile.isLitOutputRight;
		}

		// We execute the function to output lit
		updateTile();

		// Update panel (if set)
		if (tilePanel != null) {
			tilePanel.updatePanel();
		}
	}

	/**
	 * Updates the tile, returns true if a change was made (tile lit and before no
	 * for instance)
	 * 
	 * @return true if a change was made
	 */
	protected abstract void updateTile();

	private void updateRotation() {
		// Values in up, right, down and left are previous rotation value
		// Update rotation when rotating once on the right
		// So shift values to the right! Just need to save up
		boolean tmpUp = up;
		up = left;
		left = down;
		down = right;
		right = tmpUp;
	}

	/**
	 * Rotates the tile and updates neighbours from it
	 */
	public void rotate() {
		// If tile can rotate, then...
		if (canRotate) {
			// Reset tile and neighbours
			resetTile();

			// Update rotation value
			rotation = (rotation + 1) % 4; // Can't be higher than 4

			// Update sides
			updateRotation();
		}
	}
	
	public abstract String getName();

	public boolean hasUpOpened() {
		return up;
	}

	public boolean hasRightOpened() {
		return right;
	}

	public boolean hasDownOpened() {
		return down;
	}

	public boolean hasLeftOpened() {
		return left;
	}
	
	public boolean canRotate() {
		return canRotate;
	}

	public boolean isLitOutputUp() {
		return isLitOutputUp;
	}

	public boolean isLitOutputRight() {
		return isLitOutputRight;
	}

	public boolean isLitOutputDown() {
		return isLitOutputDown;
	}

	public boolean isLitOutputLeft() {
		return isLitOutputLeft;
	}

	public boolean isLitInputUp() {
		return isLitInputUp;
	}

	public boolean isLitInputRight() {
		return isLitInputRight;
	}

	public boolean isLitInputDown() {
		return isLitInputDown;
	}

	public boolean isLitInputLeft() {
		return isLitInputLeft;
	}

	public void setLitOutputUp(boolean isLitUp) {
		this.isLitOutputUp = isLitUp;
	}

	public void setLitOutputRight(boolean isLitRight) {
		this.isLitOutputRight = isLitRight;
	}

	public void setLitOutputDown(boolean isLitDown) {
		this.isLitOutputDown = isLitDown;
	}

	public void setLitOutputLeft(boolean isLitLeft) {
		this.isLitOutputLeft = isLitLeft;
	}

	public void setLitInputUp(boolean isLitInputUp) {
		this.isLitInputUp = isLitInputUp;
	}

	public void setLitInputRight(boolean isLitInputRight) {
		this.isLitInputRight = isLitInputRight;
	}

	public void setLitInputDown(boolean isLitInputDown) {
		this.isLitInputDown = isLitInputDown;
	}

	public void setLitInputLeft(boolean isLitInputLeft) {
		this.isLitInputLeft = isLitInputLeft;
	}

	public boolean isLitOutput() {
		return isLitOutputUp || isLitOutputRight || isLitOutputDown || isLitOutputLeft;
	}

	public boolean isLitInput() {
		return isLitInputUp || isLitInputRight || isLitInputDown || isLitInputLeft;
	}

	public void setNeighbour(Tile tile, Side side) {
		neighbourTiles[side.ordinal()] = tile;
	}

	public Tile[] getNeighbourTiles() {
		return neighbourTiles;
	}

	public Tile[] getOpenNeighbourTiles() {
		// Get non null neighbours
		boolean hasUpNeighbour = neighbourTiles[Side.UP.ordinal()] != null;
		boolean hasRightNeighbour = neighbourTiles[Side.RIGHT.ordinal()] != null;
		boolean hasDownNeighbour = neighbourTiles[Side.DOWN.ordinal()] != null;
		boolean hasLeftNeighbour = neighbourTiles[Side.LEFT.ordinal()] != null;

		// If they are opened, keep them
		boolean isOpenedUp = hasUpNeighbour && neighbourTiles[Side.UP.ordinal()].hasDownOpened();
		boolean isOpenedRight = hasRightNeighbour && neighbourTiles[Side.RIGHT.ordinal()].hasLeftOpened();
		boolean isOpenedDown = hasDownNeighbour && neighbourTiles[Side.DOWN.ordinal()].hasUpOpened();
		boolean isOpenedLeft = hasLeftNeighbour && neighbourTiles[Side.LEFT.ordinal()].hasRightOpened();

		Tile[] openNeighbours = new Tile[4];

		if (up && isOpenedUp && !isLitInputUp) {
			openNeighbours[Side.UP.ordinal()] = neighbourTiles[Side.UP.ordinal()];
		}

		if (right && isOpenedRight && !isLitInputRight) {
			openNeighbours[Side.RIGHT.ordinal()] = neighbourTiles[Side.RIGHT.ordinal()];
		}

		if (down && isOpenedDown && !isLitInputDown) {
			openNeighbours[Side.DOWN.ordinal()] = neighbourTiles[Side.DOWN.ordinal()];
		}

		if (left && isOpenedLeft && !isLitInputLeft) {
			openNeighbours[Side.LEFT.ordinal()] = neighbourTiles[Side.LEFT.ordinal()];
		}

		return openNeighbours;
	}

	/**
	 * Returns the list of neighbour tiles that are lit by this tile BUT that are
	 * not already lit. This can be the case with a forward tile that is activated
	 * twice.
	 * 
	 * @return the output lit neighbour tiles not already lit
	 */
	public Tile[] getOutputLitNeighbourTiles() {
		Tile[] openNeighbours = getOpenNeighbourTiles();
		Tile[] litNeighbours = new Tile[4];

		if (openNeighbours[Side.UP.ordinal()] != null && isLitOutputUp
				&& !openNeighbours[Side.UP.ordinal()].isLitInputDown()) {
			litNeighbours[Side.UP.ordinal()] = openNeighbours[Side.UP.ordinal()];
		}

		if (openNeighbours[Side.RIGHT.ordinal()] != null && isLitOutputRight
				&& !openNeighbours[Side.RIGHT.ordinal()].isLitInputLeft()) {
			litNeighbours[Side.RIGHT.ordinal()] = openNeighbours[Side.RIGHT.ordinal()];
		}

		if (openNeighbours[Side.DOWN.ordinal()] != null && isLitOutputDown
				&& !openNeighbours[Side.DOWN.ordinal()].isLitInputUp()) {
			litNeighbours[Side.DOWN.ordinal()] = openNeighbours[Side.DOWN.ordinal()];
		}

		if (openNeighbours[Side.LEFT.ordinal()] != null && isLitOutputLeft
				&& !openNeighbours[Side.LEFT.ordinal()].isLitInputRight()) {
			litNeighbours[Side.LEFT.ordinal()] = openNeighbours[Side.LEFT.ordinal()];
		}

		return litNeighbours;
	}

	public int getRotation() {
		return rotation;
	}

	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof Tile)) {
			return false;
		}

		return ((Tile) obj).tilePanel.equals(tilePanel);
	}

	@Override
	public int hashCode() {
		if (tilePanel != null) {
			return tilePanel.hashCode();
		} else {
			return super.hashCode();
		}
	}

	@Override
	public String toString() {
		// Useless...
		String notLit = " ";
		String litUpDown = "::";
		String litLeftRight = ":::";
		String coreLit = "::";
		String empty = "  ";
		String upClosed = "__";
		String downClosed = "——";
		String leftRightClosed = "|";

		String upSide = " " + upClosed + (up ? (isLitOutputUp || isLitInputUp ? litUpDown : empty) : upClosed)
				+ upClosed + " \n";
		String upClosedSide = leftRightClosed + empty
				+ (up ? (isLitOutputUp || isLitInputUp ? litUpDown : empty) : empty) + empty + leftRightClosed + "\n";
		String leftRightSide = (left ? (isLitOutputLeft || isLitInputLeft ? litLeftRight : notLit + empty)
				: leftRightClosed + empty) + (isLitOutput() ? coreLit : empty)
				+ (right ? (isLitOutputRight || isLitInputRight ? litLeftRight : empty + notLit)
						: empty + leftRightClosed)
				+ "\n";
		String downClosedSide = leftRightClosed + empty
				+ (down ? (isLitOutputDown || isLitInputDown ? litUpDown : empty) : empty) + empty + leftRightClosed
				+ "\n";
		String downSide = " " + downClosed
				+ (down ? (isLitOutputDown || isLitInputDown ? litUpDown : empty) : downClosed) + downClosed + " ";

		return upSide + upClosedSide + leftRightSide + downClosedSide + downSide;
	}

}
