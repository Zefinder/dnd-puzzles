package dnd.beammaze.logic.tile;

public class ThreeOutputTile extends PipeTile {

	public ThreeOutputTile(int initialRotation) {
		super((initialRotation & 0b11) != 1, (initialRotation & 0b11) != 2, (initialRotation & 0b11) != 3,
				(initialRotation & 0b11) != 0, initialRotation & 0b11);
	}
	
	@Override
	public String getName() {
		return "3tile";
	}

}
