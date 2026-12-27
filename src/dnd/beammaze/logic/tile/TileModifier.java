package dnd.beammaze.logic.tile;

import dnd.beammaze.logic.Tile;

public abstract class TileModifier extends Tile {

	private Tile decoratedTile;
	
	public TileModifier(Tile tile) {
		super(tile.hasUpOpened(), tile.hasRightOpened(), tile.hasDownOpened(), tile.hasLeftOpened(), tile.getRotation(),
				tile.canRotate());
		this.decoratedTile = tile;
	}
	
	public abstract String getModifierName();
	
	@Override
	public String getName() {
		return decoratedTile.getName() + "_" + getModifierName();
	}
	
}
