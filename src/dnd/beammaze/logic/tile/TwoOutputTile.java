package dnd.beammaze.logic.tile;

public class TwoOutputTile extends PipeTile {

	public TwoOutputTile(int initialRotation) {
		super((initialRotation & 0b1) == 0, (initialRotation & 0b1) == 1, (initialRotation & 0b1) == 0,
				(initialRotation & 0b1) == 1, initialRotation & 0b11);
	}

	@Override
	public String getName() {
		return "2tile";
	}
	
}
