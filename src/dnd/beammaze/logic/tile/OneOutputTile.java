package dnd.beammaze.logic.tile;

public class OneOutputTile extends PipeTile {

	public OneOutputTile(int initialRotation) {
		// Set north as initial rotation
		super((initialRotation & 0b11) == 0, (initialRotation & 0b11) == 1, (initialRotation & 0b11) == 2,
				(initialRotation & 0b11) == 3, initialRotation & 0b11);
	}

	@Override
	public String getName() {
		return "1tile";
	}
	
}
