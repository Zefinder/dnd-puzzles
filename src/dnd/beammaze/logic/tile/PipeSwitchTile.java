package dnd.beammaze.logic.tile;

import dnd.beammaze.frame.BeamLighter;
import dnd.beammaze.logic.Tile;

public class PipeSwitchTile extends Tile implements SwitchListener {

	private boolean isSwitchOpened;

	public PipeSwitchTile(boolean north, boolean east, boolean south, boolean west, int initialRotation, int switchId) {
		super(north, east, south, west, initialRotation, false);

		// Register to the switch listener map
		SwitchTile.registerListener(switchId, this);
	}

	public boolean isSwitchOpened() {
		return isSwitchOpened;
	}

	@Override
	public void onSwitchEnable() {
		isSwitchOpened = true;

		// Add this tile to the running beam
		BeamLighter.getInstance().addTileToRunningBeam(this);
	}

	@Override
	public void onSwitchDisable() {
		isSwitchOpened = false;

		// Reset tile
		resetTile();
	}
	
	@Override
	public String getName() {
		return "empty_tile";
	}

	@Override
	public void updateTile() {
		if (isSwitchOpened) {
			if (this.isLitInput()) {
				// Output light except if it's closed or if input side
				setLitOutputUp(hasUpOpened() && !isLitInputUp());
				setLitOutputRight(hasRightOpened() && !isLitInputRight());
				setLitOutputDown(hasDownOpened() && !isLitInputDown());
				setLitOutputLeft(hasLeftOpened() && !isLitInputLeft());
			}
		}
	}

	@Override
	public int hashCode() {
		return super.hashCode();
	}

}
