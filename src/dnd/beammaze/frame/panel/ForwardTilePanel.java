package dnd.beammaze.frame.panel;

import dnd.beammaze.logic.tile.ForwardTile;

public class ForwardTilePanel extends TilePanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 7056856207498290481L;

	private static final String FORWARD_TILE_IMAGE_NAME = "%s_%s_%d";
	private int tileStatus;

	public ForwardTilePanel(ForwardTile tile, String tileBaseName) {
		super(tile, tileBaseName);
	}

	public ForwardTilePanel(ForwardTile tile, String tileBaseName, int rotation) {
		super(tile, tileBaseName, rotation);
	}

	@Override
	public void updatePanel() {
		// There are 4 possible states now...
		// 2 variables is enough

		// Update states
		boolean isLitUpDown = tile.isLitInputUp() || tile.isLitInputDown();
		boolean isLitLeftRight = tile.isLitInputLeft() || tile.isLitInputRight();

		// Select the good image file
		int statusCounter = 0;
		if (isLitUpDown) {
			statusCounter += 1;
		}

		if (isLitLeftRight) {
			statusCounter += 2;
		}

		// Compute tile status:
		// If counter is 3, then the status is 3
		int tileStatus = 0;
		if (statusCounter == 1) {
			// If counter is 1 (up down), then if rotation is 0 or 2 the first image is
			// used, else it's the second
			tileStatus = statusCounter + (tile.getRotation() & 0b1);
		} else if (statusCounter == 2) {
			// If counter is 2 (left right), then if rotation is
			tileStatus = statusCounter - (tile.getRotation() & 0b1);
		} else if (statusCounter == 3) {
			tileStatus = 3;
		}

		// It changed so change image!
		if (this.tileStatus != tileStatus) {

			// Update status
			this.tileStatus = tileStatus;

			// Change image and repaint
			String litString = tile.isLitInput() ? LIT : UNLIT;
			if (tileStatus != 0) {
				tileImage = TILE_READER
						.getTile(String.format(FORWARD_TILE_IMAGE_NAME, tileBaseName, litString, tileStatus));
			} else {
				tileImage = TILE_READER.getTile(String.format(TILE_IMAGE_NAME, tileBaseName, litString));
			}
		}

		this.repaint();
	}

}
