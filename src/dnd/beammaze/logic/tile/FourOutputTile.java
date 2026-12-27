package dnd.beammaze.logic.tile;

public class FourOutputTile extends PipeTile {

	public FourOutputTile(int initialRotation) {
		super(true, true, true, true, initialRotation);
	}
	
	@Override
	public String getName() {
		return "4tile";
	}

}
