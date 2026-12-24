package dnd.fliptiles.frame;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import dnd.fliptiles.logic.Board;
import dnd.fliptiles.logic.SaveManager;
import dnd.fliptiles.logic.Tile;

public class GameFrame extends JFrame implements WindowListener, TileFlipListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2386714916409906121L;

	private Board board;

	public GameFrame(Tile[][] tiles) {
		this.setTitle("Test");
		this.setSize(800, 800);
		this.setLocationRelativeTo(null);
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		this.addWindowListener(this);

		List<TilePanel> tilePanels = new ArrayList<TilePanel>();

		JPanel panel = new JPanel();
		panel.setLayout(new GridBagLayout());

		int row = tiles.length;
		int column = tiles[0].length;

		this.board = new Board(row, column);
		for (int i = 0; i < row; i++) {
			for (int j = 0; j < column; j++) {
				board.addTile(tiles[i][j]);
				Random r = new Random();
				int runeNumber = r.nextInt(4);
				tilePanels.add(new TilePanel(tiles[i][j], String.format("rune%d", runeNumber + 1)));
			}
		}
		this.board.setTileFlipListener(this);

		GridBagConstraints c = new GridBagConstraints();
		for (int y = 0; y < row; y++) {
			for (int x = 0; x < column; x++) {
				c.gridx = x;
				c.gridy = y;

				// Add the tile panel to the JPanel
				panel.add(tilePanels.get(x + column * y), c);
			}
		}

		this.add(panel);

		this.setVisible(false);
	}

	public void initFrame() {
		this.setVisible(true);
	}

	@Override
	public void windowOpened(WindowEvent e) {
	}

	@Override
	public void windowIconified(WindowEvent e) {
	}

	@Override
	public void windowDeiconified(WindowEvent e) {
	}

	@Override
	public void windowDeactivated(WindowEvent e) {
	}

	@Override
	public void windowClosing(WindowEvent e) {
		// Write in the sav file
		try {
			SaveManager.getInstance().saveGame(board);
		} catch (IOException e1) {
			e1.printStackTrace();
		}
	}

	@Override
	public void windowClosed(WindowEvent e) {
	}

	@Override
	public void windowActivated(WindowEvent e) {
	}

	@Override
	public void onTileFlip() {
		if (board.isBoardComplete()) {
			JOptionPane.showMessageDialog(null, "Bravo!", "Fin!", JOptionPane.INFORMATION_MESSAGE);
			System.exit(0);
		}
	}

}
