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
import dnd.beammaze.logic.tile.FourOutputTile;
import dnd.beammaze.logic.tile.OneOutputTile;
import dnd.beammaze.logic.tile.PipeSwitchTile;
import dnd.beammaze.logic.tile.PipeTile;
import dnd.beammaze.logic.tile.SideTile;
import dnd.beammaze.logic.tile.StartTile;
import dnd.beammaze.logic.tile.SwitchTile;
import dnd.beammaze.logic.tile.ThreeOutputTile;
import dnd.beammaze.logic.tile.TwoOutputLTile;
import dnd.beammaze.logic.tile.TwoOutputTile;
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

	// Basic tile ids
	private static final char START_TILE_ID = 'i';
	private static final char END_TILE_ID = 'o';
	private static final char EMPTY_TILE_ID = '0';
	private static final char ONE_OUTPUT_TILE_ID = '1';
	private static final char TWO_OUTPUT_TILE_ID = '2';
	private static final char THREE_OUTPUT_TILE_ID = '3';
	private static final char FOUR_OUTPUT_TILE_ID = '4';

	// Advanced tile ids
	private static final char SWITCH_TILE_ID = 's';

	// Modifiers
	private static final char L_SHAPE_MODIFIER = 'L';
	private static final char FORWARD_MODIFIER = 'F';
	private static final char SIDE_MODIFIER = 'S';
	private static final char SWITCH_MODIFIER = 's'; // Must be followed by a number

	// Rotation
	private static final char ROTATION_SEPARATOR = '/';

	// Variant
	private static final char VARIANT_SEPARATOR = ':';

	// Regex
	private static final Pattern ROTATION_PATTERN = Pattern.compile(".+" + ROTATION_SEPARATOR + "([0-9]+).*");
	private static final Pattern VARIANT_PATTERN = Pattern.compile(VARIANT_SEPARATOR + "([0-9]+)");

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
			line = line.replace(" ", "");
			// Line has the form <id><modifier>*(/<rotation>)(:<variant>)
			// Skip if line is empty
			if (line.isEmpty()) {
				continue;
			}

			// First extract rotation and variant if any
			int rotation = 0;
			matcher = ROTATION_PATTERN.matcher(line);
			if (matcher.matches()) {
				rotation = Integer.valueOf(matcher.group(1));
			}

			int variant = 0;
			matcher = VARIANT_PATTERN.matcher(line);
			if (matcher.matches()) {
				variant = Integer.valueOf(matcher.group(1));
			}

			boolean isLShaped = false;
			boolean isForward = false;
			boolean isSide = false;
			boolean expectsSwitchId = false;
			boolean hasSwitch = false;
			int switchId = 0;

			// Extract id and iterate over the remaining chars for modifiers
			char id = line.charAt(0);

			for (int i = 1; i < line.length(); i++) {
				char c = line.charAt(i);

				if (expectsSwitchId) {
					// We wait for digits, continue process if getting something else
					if (c >= '0' && c <= '9') {
						// Shift by one digit to the left and add new digit
						switchId = 10 * switchId + (c - '0');
					} else {
						// Exit switch id mode
						hasSwitch = true;
						expectsSwitchId = false;
					}
				}

				// Break if rotation or variant separator
				if (c == ROTATION_SEPARATOR || c == VARIANT_SEPARATOR) {
					break;
				}

				switch (c) {
				case L_SHAPE_MODIFIER:
					isLShaped = true;
					break;

				case FORWARD_MODIFIER:
					isForward = true;
					break;

				case SIDE_MODIFIER:
					isSide = true;
					break;

				case SWITCH_MODIFIER:
					expectsSwitchId = true;
					break;

				default:
					break;
				}
			}

			// Build tile
			Tile tile = new EmptyTile();
			switch (id) {
			case START_TILE_ID:
				tile = new StartTile((rotation & 0b11) == 0, (rotation & 0b11) == 1, (rotation & 0b11) == 2,
						(rotation & 0b11) == 4, rotation);
				break;

			case END_TILE_ID:
				tile = new EndTile((rotation & 0b11) == 0, (rotation & 0b11) == 1, (rotation & 0b11) == 2,
						(rotation & 0b11) == 4, rotation);
				break;
			case EMPTY_TILE_ID:
				tile = new EmptyTile();
				break;

			case ONE_OUTPUT_TILE_ID:
				tile = new OneOutputTile(rotation);
				break;

			case TWO_OUTPUT_TILE_ID:
				if (isLShaped) {
					tile = new TwoOutputLTile(rotation);
				} else {
					tile = new TwoOutputTile(rotation);
				}
				break;

			case THREE_OUTPUT_TILE_ID:
				tile = new ThreeOutputTile(rotation);
				break;

			case FOUR_OUTPUT_TILE_ID:
				tile = new FourOutputTile(rotation);
				break;

			default:
				tile = new EmptyTile();
				break;
			}

			// Add modifiers
			if (isForward) {
				tile = new ForwardTile(tile);
			} else if (isSide) {

			} else if (hasSwitch) {

			}

			// Add tile to board
			board.addTile(tile);

			// Create tile panel
			TilePanel tilePanel;
			if (isForward) {
				tilePanel = new ForwardTilePanel(tile, rotation);
			} else if (isSide) {
				tilePanel = new TilePanel(tile, rotation);
			} else if (hasSwitch) {
				tilePanel = new TilePanel(tile, rotation);
			} else {
				tilePanel = new TilePanel(tile, rotation);
			}

			tile.setTilePanel(tilePanel);
			tilePanels.add(tilePanel);

			lineNumber += 1;
		}

		// Close reader
		reader.close();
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
