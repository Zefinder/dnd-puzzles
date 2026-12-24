package dnd.fliptiles.logic;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class SaveManager {

	private static final File SAVE_FILE = new File("./fliptiles.sav");
	private static final SaveManager instance = new SaveManager();

	private Tile[][] gameTiles;

	// Singleton implementation
	private SaveManager() {
		// Check if file exists
		if (!SAVE_FILE.exists()) {
			System.err.println("Save file does not exist, exit...");
			System.exit(1);
		}

		// Read save file (first line is row,column)
		try {
			String line;
			BufferedReader reader = new BufferedReader(new FileReader(SAVE_FILE));

			line = reader.readLine();
			String[] rowCol = line.split(",");
			int row = Integer.valueOf(rowCol[0]);
			int column = Integer.valueOf(rowCol[1]);
			gameTiles = new Tile[row][column];
			
			for (int i = 0; i < row; i++) {
				line = reader.readLine();
				String[] tilesString = line.split(" ");
				
				for (int j = 0; j < column; j++) {
					gameTiles[i][j] = new Tile(Integer.valueOf(tilesString[j]));
				}
			}
			reader.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public Tile[][] getGameTiles() {
		return gameTiles;
	}
	
	public void saveGame(Board board) throws IOException {
		BufferedWriter writer = new BufferedWriter(new FileWriter(SAVE_FILE));
		
		// Write row and columns
		writer.write(String.format("%d,%d\n", gameTiles.length, gameTiles[0].length));
		
		// Write board
		writer.write(board.toString());
		
		writer.close();
	}

	public static SaveManager getInstance() {
		return instance;
	}
}
