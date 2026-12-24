package dnd.beammaze.parser;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.File;
import java.io.IOException;
import java.util.List;

import dnd.beammaze.frame.panel.BoardPanel;
import dnd.beammaze.frame.panel.TilePanel;
import dnd.beammaze.logic.Board;
import dnd.beammaze.parser.exception.TileParserException;

public class BoardPanelBuilder {

	private BoardPanelBuilder() {

	}

	/**
	 * Creates the panel for the specified tile file
	 * 
	 * @param tileFile the tile file
	 * @throws IOException
	 * @throws TileParserException 
	 */
	public static BoardPanel createBoardPanel(File tileFile) throws IOException, TileParserException {
		// Parse the tile file
		TileFileParser parser = new TileFileParser(tileFile);
		parser.parseFile();
		
		// Get all important data from the parser such as the board and tile panels
		System.out.println("Creating board...");
		Board board = parser.getBoard();
		int width = board.getWidth();
		int height = board.getHeight();
		List<TilePanel> tilePanels = parser.getTilePanels();
		
		// Init JPanel
		BoardPanel boardPanel = new BoardPanel(board);
		boardPanel.setLayout(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		
		// Add panels in the right order
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				c.gridx = x;
				c.gridy = y;
				
				// Add the tile panel to the JPanel
				boardPanel.add(tilePanels.get(x + width * y), c);
			}
		}
		
		return boardPanel;
	}

}
