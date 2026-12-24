package dnd.beammaze.frame;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

/**
 * This class is meant to read all tiles that is in the tile resource folder. It
 * is implemented as a Singleton to be sure that the user does not use it. It
 * keeps the tiles within a Hashmap so they can be accessed at any time.
 */
public class TileReader {

	private static final Map<String, BufferedImage> tilesMap = new HashMap<String, BufferedImage>();
	private static final TileReader instance = new TileReader();	

	private static void initTiles() throws IOException {
		List<String> tileList = new ArrayList<String>();

		// Read tiles in the txt file listing all tiles
		try (InputStream in = TileReader.class.getResourceAsStream("tiles/tile_list.txt");
				BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
			String line;
			while ((line = reader.readLine()) != null) {
				tileList.add(line);
			}
		}
		
		System.out.println("Registering tiles...");
		// Read tiles in the res folder
		for (String tileFilename : tileList) {
			try (InputStream in = TileReader.class.getResourceAsStream("tiles/" + tileFilename)) {
				BufferedImage tileImage = ImageIO.read(in);
				System.out.println(String.format("Registered tile %s", tileFilename));
				tilesMap.put(tileFilename.split("[.]")[0], tileImage);
			}
		}
	}

	private TileReader() {
		try {
			initTiles();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public BufferedImage getTile(String tileName) {
		return tilesMap.get(tileName);
	}

	public static TileReader getInstance() {
		return instance;
	}

}
