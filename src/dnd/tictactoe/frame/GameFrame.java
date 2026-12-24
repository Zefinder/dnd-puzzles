package dnd.tictactoe.frame;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.net.UnknownHostException;

import javax.swing.JFrame;
import javax.swing.JPanel;

import dnd.tictactoe.listener.GameStatusListener;
import dnd.tictactoe.listener.ListenerManager;
import dnd.tictactoe.logic.Board;
import dnd.tictactoe.logic.Tile;
import dnd.tictactoe.network.TicTacToeClient;

public class GameFrame extends JFrame implements GameStatusListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8629769028207144899L;

	public GameFrame(String host, int port) throws UnknownHostException, IOException {
		this.setTitle("Morpions");
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setSize(550, 560);
		this.setLocationRelativeTo(null);
		ListenerManager.getInstance().registerGameStatusListener(this);

		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.anchor = GridBagConstraints.CENTER;
		c.insets = new Insets(5, 5, 5, 5);

		Board board = new Board();

		for (int i = 0; i < Board.ROW_NUMBER; i++) {
			for (int j = 0; j < Board.COLUMN_NUMBER; j++) {
				c.gridx = j;
				c.gridy = i;

				Tile tile = new Tile(board);
				board.addTile(tile);
				TilePanel tilePanel = new TilePanel(tile, i, j);
				addTilePanel(c, mainPanel, tilePanel);
			}
		}

		TicTacToeClient.createClient(host, port, board);
		this.getContentPane().add(mainPanel);

		this.setVisible(false);
	}

	private void addTilePanel(GridBagConstraints c, JPanel mainPanel, TilePanel panel) {
		mainPanel.add(panel, c);
	}

	@Override
	public void onGameStarted(boolean isTurnNow, TicTacToeClient client) {
		initFrame();
	}
	
	public void initFrame() {
		this.setVisible(true);
	}

}
