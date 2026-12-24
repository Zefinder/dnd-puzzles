package dnd.fliptiles;

import dnd.fliptiles.frame.GameFrame;
import dnd.fliptiles.logic.SaveManager;
import dnd.fliptiles.logic.Tile;

public class Launch {

	public static void main(String[] args) {
		Tile[][] tiles = SaveManager.getInstance().getGameTiles();
		GameFrame frame = new GameFrame(tiles);
		frame.initFrame();
		
	}

}
