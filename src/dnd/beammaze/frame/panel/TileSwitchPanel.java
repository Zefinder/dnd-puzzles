package dnd.beammaze.frame.panel;

import dnd.beammaze.logic.tile.PipeSwitchTile;

public class TileSwitchPanel extends TilePanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6136730788049092887L;
	private static final String TILE_SWITCH_TILE_IMAGE_NAME_PARTIAL = "%s_%s_s%s_%d";
	private static final String TILE_SWITCH_TILE_IMAGE_NAME = "%s_%s_s%s";

	public TileSwitchPanel(PipeSwitchTile tile, String tileBaseName) {
		super(tile, tileBaseName);
	}

	public TileSwitchPanel(PipeSwitchTile tile, String tileBaseName, int rotation) {
		super(tile, tileBaseName, rotation);
	}

	@Override
	public void updatePanel() {
		PipeSwitchTile switchTile = (PipeSwitchTile) tile;

		if (!switchTile.isLitInput()) {
			if (switchTile.isSwitchOpened()) {
				tileImage = TILE_READER.getTile(String.format(TILE_SWITCH_TILE_IMAGE_NAME, tileBaseName, UNLIT, LIT));
			} else {
				tileImage = TILE_READER.getTile(String.format(TILE_IMAGE_NAME, tileBaseName, UNLIT));
			}
		} else {
			// Tile is lit, if switch is opened, then no thinking needed
			if (switchTile.isSwitchOpened()) {
				tileImage = TILE_READER.getTile(String.format(TILE_SWITCH_TILE_IMAGE_NAME, tileBaseName, LIT, LIT));
			} else {
				// Else do like in SideTilePanel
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

				// Remove rotation and 1 to be in [0, 3]
				statusCounter = (statusCounter - 1 - tile.getRotation()) % 4;

				// Java a % b is negative if a is negative, so add 4 to get a positive number
				if (statusCounter < 0) {
					statusCounter += 4;
				}

				// Re-add 1 to be in [1, 4]
				statusCounter += 1;

				tileImage = TILE_READER.getTile(
						String.format(TILE_SWITCH_TILE_IMAGE_NAME_PARTIAL, tileBaseName, LIT, UNLIT, statusCounter));
			}
		}

		this.repaint();
	}
}
