package dnd.beammaze.frame.panel;

import dnd.beammaze.logic.tile.SideTile;

public class SideTilePanel extends TilePanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7423633411092813344L;
	private static final String SIDE_TILE_IMAGE_NAME = "%s_%s_%d";

	private int tileStatus;

	public SideTilePanel(SideTile tile, String tileBaseName) {
		super(tile, tileBaseName);
	}

	public SideTilePanel(SideTile tile, String tileBaseName, int rotation) {
		super(tile, tileBaseName, rotation);
	}

	public void updatePanel() {
		// Select the good image file
		int statusCounter = 0;
		if (tile.isLitInputUp()) {
			statusCounter = 1;
		}

		if (tile.isLitInputRight()) {
			statusCounter = 2;
		}
		
		if (tile.isLitInputDown()) {
			statusCounter = 3;
		}
		
		if (tile.isLitInputLeft()) {
			statusCounter = 4;
		}

		// Compute tile status: remove rotation from tile status
		int tileStatus = 0;
		if (statusCounter != 0) {
			// Remove rotation and 1 to be in [0, 3]
			tileStatus = (statusCounter - 1 - tile.getRotation()) % 4;
			
			// Java a % b is negative if a is negative, so add 4 to get a positive number
			if (tileStatus < 0) {
				tileStatus += 4;
			}
			
			// Re-add 1 to be in [1, 4]
			tileStatus += 1;
		}

		// It changed so change image!
		if (this.tileStatus != tileStatus) {
			// Update status
			this.tileStatus = tileStatus;

			// Change image and repaint
			String litString = tile.isLitInput() ? LIT : UNLIT;
			if (tileStatus != 0) {
				tileImage = TILE_READER
						.getTile(String.format(SIDE_TILE_IMAGE_NAME, tileBaseName, litString, tileStatus));
			} else {
				tileImage = TILE_READER.getTile(String.format(TILE_IMAGE_NAME, tileBaseName, litString));
			}
		}
		
		this.repaint();
	}
}
