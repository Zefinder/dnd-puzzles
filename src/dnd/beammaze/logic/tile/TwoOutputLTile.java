package dnd.beammaze.logic.tile;

public class TwoOutputLTile extends PipeTile {

	public TwoOutputLTile(int initialRotation) {
		super((initialRotation & 0b11) == 3 || (initialRotation & 0b11) == 0,
				(initialRotation & 0b11) == 0 || (initialRotation & 0b11) == 1,
				(initialRotation & 0b11) == 1 || (initialRotation & 0b11) == 2,
				(initialRotation & 0b11) == 2 || (initialRotation & 0b11) == 3, initialRotation & 0b11);
	}

	@Override
	public String getName() {
		return "2tile_L";
	}	
	
}
