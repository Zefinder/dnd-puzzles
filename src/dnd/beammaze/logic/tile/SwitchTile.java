package dnd.beammaze.logic.tile;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import dnd.beammaze.frame.panel.TilePanel;
import dnd.beammaze.logic.Tile;

public class SwitchTile extends Tile {

	// Save all listeners for every type of switch
	private static final Map<Integer, Set<SwitchListener>> LISTENER_MAP = new HashMap<Integer, Set<SwitchListener>>();

	private int switchId;

	/**
	 * Registers the listener to the specified switch id. Note that this can be used
	 * even if the switch have not been created yet.
	 * 
	 * @param switchId the switch id
	 * @param listener the listener to register
	 */
	public static final void registerListener(int switchId, SwitchListener listener) {
		LISTENER_MAP.computeIfAbsent(switchId, k -> new HashSet<SwitchListener>()).add(listener);
	}

	public SwitchTile(boolean north, boolean east, boolean south, boolean west, int rotation, boolean canRotate,
			int switchId) {
		super(north, east, south, west, rotation, canRotate);
		this.switchId = switchId;

		// Create the set if it doesn't already exist
		LISTENER_MAP.computeIfAbsent(switchId, k -> new HashSet<SwitchListener>());
	}

	@Override
	public void resetTile() {
		super.resetTile();

		// Notify all listeners of this switch that this switch has been disabled
		LISTENER_MAP.get(switchId).forEach(listener -> listener.onSwitchDisable());
	}
	
	@Override
	public String getName() {
		return "empty_tile";
	}

	@Override
	protected void updateTile() {
		if (this.isLitInput()) {
			// Notify all listeners of this switch that this switch has been enabled
			// Must be done on another thread to avoid infinite loop
			new Thread(() -> LISTENER_MAP.get(switchId).forEach(listener -> listener.onSwitchEnable())).start();
		}
	}

	@Override
	public void setTilePanel(TilePanel tilePanel) {
		super.setTilePanel(tilePanel);
	}

}
