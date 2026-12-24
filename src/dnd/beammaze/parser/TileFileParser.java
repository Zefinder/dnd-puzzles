package dnd.beammaze.parser;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dnd.beammaze.frame.panel.ForwardTilePanel;
import dnd.beammaze.frame.panel.SideTilePanel;
import dnd.beammaze.frame.panel.TilePanel;
import dnd.beammaze.frame.panel.TileSwitchPanel;
import dnd.beammaze.logic.Board;
import dnd.beammaze.logic.Tile;
import dnd.beammaze.logic.tile.EmptyTile;
import dnd.beammaze.logic.tile.EndTile;
import dnd.beammaze.logic.tile.ForwardTile;
import dnd.beammaze.logic.tile.PipeSwitchTile;
import dnd.beammaze.logic.tile.PipeTile;
import dnd.beammaze.logic.tile.SideTile;
import dnd.beammaze.logic.tile.StartTile;
import dnd.beammaze.logic.tile.SwitchTile;
import dnd.beammaze.parser.exception.TileParserException;

public class TileFileParser {

	private static final String START_TILE_TYPE = "start_tile";
	private static final String END_TILE_TYPE1 = "end_tile1";
	private static final String END_TILE_TYPE2 = "end_tile2";
	private static final String END_TILE_TYPE3 = "end_tile3";
	private static final String END_TILE_TYPE4 = "end_tile4";
	private static final String EMPTY_TILE_TYPE = "empty_tile";
	private static final String ONE_TILE_TYPE = "1tile";
	private static final String TWO_TILE_TYPE = "2tile";
	private static final String TWO_L_TILE_TYPE = "2tile_L";
	private static final String TWO_L_SWITCH1_TILE_TYPE = "2tile_L_switch1";
	private static final String TWO_L_SWITCH2_TILE_TYPE = "2tile_L_switch2";
	private static final String THREE_TILE_TYPE = "3tile";
	private static final String THREE_TILE_FORWARD_TYPE = "3tile_forward";
	private static final String THREE_TILE_SIDE_TYPE = "3tile_side";
	private static final String FOUR_TILE_TYPE = "4tile";
	private static final String FOUR_TILE_FORWARD_TYPE = "4tile_forward";
	private static final String FOUR_TILE_SIDE_TYPE = "4tile_side";
	private static final String SWITCH1 = "switch1";
	private static final String SWITCH2 = "switch2";

	private static final Pattern BOARD_SIZE_PATTERN = Pattern.compile("([0-9]*),([0-9]*)");
	private static final Pattern TILE_PATTERN = Pattern.compile(String.format(
			"(%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%s),([0-3])", START_TILE_TYPE, END_TILE_TYPE1,
			END_TILE_TYPE2, END_TILE_TYPE3, END_TILE_TYPE4, EMPTY_TILE_TYPE, ONE_TILE_TYPE, TWO_TILE_TYPE,
			TWO_L_TILE_TYPE, TWO_L_SWITCH1_TILE_TYPE, TWO_L_SWITCH2_TILE_TYPE, THREE_TILE_TYPE, THREE_TILE_FORWARD_TYPE,
			THREE_TILE_SIDE_TYPE, FOUR_TILE_TYPE, FOUR_TILE_FORWARD_TYPE, FOUR_TILE_SIDE_TYPE, SWITCH1, SWITCH2));

	private File tileFile;
	private Board board;
	private List<TilePanel> tilePanels;

	/**
	 * <p>
	 * Reads the tile file. A tile file has the following structure:
	 * <ul>
	 * <li>&lt;number of lines&gt;,&lt;number of columns&gt;
	 * <li>&lt;tile type&gt;,&lt;position of open space&gt;
	 * <li>...
	 * </ul>
	 * 
	 * Where tile type can be the following:
	 * <ul>
	 * <li>start_tile for start tile
	 * <li>end_tile1, end_tile2, end_tile3, end_tile4 for an end tile
	 * <li>empty_tile for empty tile
	 * <li>1tile for a one opening tile
	 * <li>2tile for a 2 opening tile not turning (you only need to specify one of
	 * the open spaces)
	 * <li>2tile_L for a 2 opening tile in a L shape (you only need to specify one
	 * of the open spaces, the other one will be at 90° on the right)
	 * <li>3tile for a 3 opening tile (you only need to specify one of the open
	 * spaces, the middle one will be at 90° on the right)
	 * <li>4tile for a completely open tile
	 * </ul>
	 * 
	 * The position of the open spaces are deduced from one open space. It is
	 * represented by a digit: 0 (up), 1 (right), 2 (down), 3 (left)
	 * 
	 * TODO You can add a modifier to some tiles. To do so, after the tile type add
	 * a / and the corresponding modifier :
	 * <ul>
	 * <li>C for the crossing modifier
	 * <li>D for the deviating modifier
	 * </ul>
	 * </p>
	 * 
	 * <p>
	 * Tiles are separated by a new line, and the board is filled from left to
	 * right, top to bottom.
	 * </p>
	 * 
	 * @param tileFile the file where to get the tiles
	 * @throws IOException if the file does not exist
	 */
	public TileFileParser(File tileFile) throws IOException {
		if (!tileFile.exists()) {
			throw new IOException("Tile file does not exist");
		}

		this.tileFile = tileFile;
	}

	/**
	 * Parses the file, creating all {@link Tile}s, the {@link Board} and all
	 * {@link TilePanel}s.
	 * 
	 * @throws IOException
	 * @throws TileParserException
	 */
	public void parseFile() throws IOException, TileParserException {
		System.out.println(String.format("Reading file %s...", tileFile.getName()));
		
		// Reset tile panel list
		tilePanels = new ArrayList<TilePanel>();

		// We already know that the file exists so it's super!
		BufferedReader reader = new BufferedReader(new FileReader(tileFile));
		String line;
		Matcher matcher;

		// The first line is the number of lines and columns of the board
		line = reader.readLine();
		matcher = BOARD_SIZE_PATTERN.matcher(line);
		if (!matcher.matches()) {
			reader.close();
			throw new TileParserException("Tile file failed to be parsed: line 1 must have the following form "
					+ BOARD_SIZE_PATTERN.pattern());
		}

		// Create the board with the line information
		// Be careful, group 0 is the whole expression
		int lineNumber = Integer.parseInt(matcher.group(1));
		int columnNumber = Integer.parseInt(matcher.group(2));
		board = new Board(columnNumber, lineNumber);

		// Read the rest of the lines, create tiles and panels
		lineNumber = 2;
		while ((line = reader.readLine()) != null) {
			// Gets all informations from the line
			matcher = TILE_PATTERN.matcher(line);
			if (!matcher.matches()) {
				reader.close();
				throw new TileParserException(String.format(
						"Tile file failed to be parsed: line %d must have the following form %s (given %s)", lineNumber,
						TILE_PATTERN.pattern(), line));
			}

			String tileType = matcher.group(1);
			int openDirection = Integer.parseInt(matcher.group(2));
			Tile tile;

			switch (tileType) {
			case START_TILE_TYPE:
				tile = createStartTile(openDirection);
				break;

			case END_TILE_TYPE1:
			case END_TILE_TYPE2:
			case END_TILE_TYPE3:
			case END_TILE_TYPE4:
				tile = createEndTile(openDirection);
				break;

			case ONE_TILE_TYPE:
				tile = createOneTile(openDirection);
				break;

			case TWO_TILE_TYPE:
				tile = createTwoTile(openDirection);
				break;

			case TWO_L_TILE_TYPE:
				tile = createTwoLTile(openDirection);
				break;

			case TWO_L_SWITCH1_TILE_TYPE:
			case TWO_L_SWITCH2_TILE_TYPE:
				tile = createTwoLSwitchTile(openDirection, tileType);
				break;

			case THREE_TILE_TYPE:
				tile = createThreeTile(openDirection);
				break;

			case THREE_TILE_FORWARD_TYPE:
				tile = createThreeForwardTile(openDirection);
				break;

			case THREE_TILE_SIDE_TYPE:
				tile = createThreeSideTile(openDirection);
				break;

			case FOUR_TILE_TYPE:
				tile = createFourTile();
				break;

			case FOUR_TILE_FORWARD_TYPE:
				tile = createFourForwardTile();
				break;

			case FOUR_TILE_SIDE_TYPE:
				tile = createFourSideTile();
				break;

			case SWITCH1:
			case SWITCH2:
				tile = createSwitchTile(openDirection, tileType);
				break;

			case EMPTY_TILE_TYPE:
			default:
				// Not yet implemented so put an empty tile
				tile = new EmptyTile();
				break;
			}

			// Add tile to board
			board.addTile(tile);

			// Create tile panel
			TilePanel tilePanel;
			if (tile instanceof ForwardTile) {
				tilePanel = new ForwardTilePanel((ForwardTile) tile, tileType, openDirection);
			} else if (tile instanceof SideTile) {
				tilePanel = new SideTilePanel((SideTile) tile, tileType, openDirection);
			} else if (tile instanceof PipeSwitchTile) {
				tilePanel = new TileSwitchPanel((PipeSwitchTile) tile, tileType, openDirection);
			} else {
				tilePanel = new TilePanel(tile, tileType, openDirection);
			}

			tile.setTilePanel(tilePanel);
			tilePanels.add(tilePanel);

			lineNumber += 1;
		}

		// Close reader
		reader.close();
	}

	private Tile createStartTile(int orientation) {
		boolean[] sides = { false, false, false, false };
		sides[orientation] = true;
		return new StartTile(sides[0], sides[1], sides[2], sides[3], orientation);
	}

	private Tile createEndTile(int orientation) {
		boolean[] sides = { false, false, false, false };
		sides[orientation] = true;
		return new EndTile(sides[0], sides[1], sides[2], sides[3], orientation);
	}

	private Tile createOneTile(int orientation) {
		boolean[] sides = { false, false, false, false };
		sides[orientation] = true;
		return new PipeTile(sides[0], sides[1], sides[2], sides[3], orientation);
	}

	private Tile createTwoTile(int orientation) {
		boolean[] sides = { false, false, false, false };
		sides[orientation] = true;
		sides[(orientation + 2) % 4] = true;
		return new PipeTile(sides[0], sides[1], sides[2], sides[3], orientation);
	}

	private Tile createTwoLTile(int orientation) {
		boolean[] sides = { false, false, false, false };
		sides[orientation] = true;
		sides[(orientation + 1) % 4] = true;
		return new PipeTile(sides[0], sides[1], sides[2], sides[3], orientation);
	}

	private Tile createTwoLSwitchTile(int orientation, String tileType) {
		boolean[] sides = { false, false, false, false };
		sides[orientation] = true;
		sides[(orientation + 1) % 4] = true;

		// The last character of the type is the switch id
		int switchId = tileType.charAt(tileType.length() - 1) - '0';

		return new PipeSwitchTile(sides[0], sides[1], sides[2], sides[3], orientation, switchId);
	}

	private Tile createThreeTile(int orientation) {
		boolean[] sides = { false, false, false, false };
		sides[orientation] = true;
		sides[(orientation + 1) % 4] = true;
		sides[(orientation + 2) % 4] = true;
		return new PipeTile(sides[0], sides[1], sides[2], sides[3], orientation);
	}

	private Tile createThreeForwardTile(int orientation) {
		boolean[] sides = { false, false, false, false };
		sides[orientation] = true;
		sides[(orientation + 1) % 4] = true;
		sides[(orientation + 2) % 4] = true;
		return new ForwardTile(sides[0], sides[1], sides[2], sides[3], orientation);
	}

	private Tile createThreeSideTile(int orientation) {
		boolean[] sides = { false, false, false, false };
		sides[orientation] = true;
		sides[(orientation + 1) % 4] = true;
		sides[(orientation + 2) % 4] = true;
		return new SideTile(sides[0], sides[1], sides[2], sides[3], orientation);
	}

	private Tile createFourTile() {
		return new PipeTile(true, true, true, true, 0);
	}

	private Tile createFourForwardTile() {
		return new ForwardTile(true, true, true, true, 0);
	}

	private Tile createFourSideTile() {
		return new SideTile(true, true, true, true, 0);
	}

	private Tile createSwitchTile(int orientation, String tileType) {
		boolean[] sides = { false, false, false, false };
		sides[orientation] = true;

		// The last character of the type is the switch id
		int switchId = tileType.charAt(tileType.length() - 1) - '0';
		return new SwitchTile(sides[0], sides[1], sides[2], sides[3], orientation, false, switchId);
	}

	/**
	 * Returns the parsed board
	 * 
	 * @return the parsed board
	 */
	public Board getBoard() {
		return this.board;
	}

	/**
	 * Returns the tile panel list
	 * 
	 * @return the tile panel list
	 */
	public List<TilePanel> getTilePanels() {
		return tilePanels;
	}

}
