package dnd.tictactoe.frame;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.swing.JPanel;

import dnd.tictactoe.listener.GameStatusListener;
import dnd.tictactoe.listener.ListenerManager;
import dnd.tictactoe.listener.TurnListener;
import dnd.tictactoe.logic.Tile;
import dnd.tictactoe.logic.TileState;
import dnd.tictactoe.network.TicTacToeClient;
import dnd.tictactoe.network.packet.toserver.AskSetTilePacket;

public class TilePanel extends JPanel implements MouseListener, TurnListener, GameStatusListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 909229902580087567L;
	private static final int TILE_SIZE = 150;
	private static final Color GREY = new Color(0xAA, 0xAA, 0xAA);

	private static final String CIRCLE_IMG_NAME = "circle";
	private static final String CROSS_IMG_NAME = "cross";
	private static final String END_TTL_STRING = "_0";

	private static final TileReader TILE_READER = TileReader.getInstance();

	private Tile tile;
	private int xIndex;
	private int yIndex;
	private TicTacToeClient client;

	private boolean isTurnNow;
	private boolean isMouseIn;

	public TilePanel(Tile tile, int xIndex, int yIndex) {
		this.tile = tile;
		this.xIndex = xIndex;
		this.yIndex = yIndex;
		tile.setTilePanel(this);
		this.addMouseListener(this);
		ListenerManager.getInstance().registerTurnListener(this);
		ListenerManager.getInstance().registerGameStatusListener(this);
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(TILE_SIZE, TILE_SIZE);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		Graphics2D g2 = (Graphics2D) g;
		// Set rectangle
		g2.setColor(GREY);
		g2.fillRect(0, 0, TILE_SIZE, TILE_SIZE);

		// Set border if mouse is in
		if (isTurnNow && isMouseIn) {
			g2.setColor(Color.BLACK);
			g2.setStroke(new BasicStroke(3));
			g2.drawRect(0, 0, TILE_SIZE, TILE_SIZE);
		}

		TileState state = tile.getState();
		int ttl = tile.getTtl();
		String img_name = "";

		switch (state) {
		case CIRCLE:
			img_name = CIRCLE_IMG_NAME;
			if (ttl == 1) {
				img_name += END_TTL_STRING;
			}
			break;

		case CROSS:
			img_name = CROSS_IMG_NAME;
			if (ttl == 1) {
				img_name += END_TTL_STRING;
			}
			break;

		case EMPTY:
			break;
		}

		if (!img_name.equals("")) {
			BufferedImage img = TILE_READER.getTile(img_name);
			g2.drawImage(img, (TILE_SIZE - img.getWidth()) / 2, (TILE_SIZE - img.getHeight()) / 2, null);
		}

	}

	@Override
	public void mouseClicked(MouseEvent e) {
	}

	@Override
	public void mousePressed(MouseEvent e) {
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		if (isTurnNow && tile.getState() == TileState.EMPTY) {
			try {
				client.sendPacket(new AskSetTilePacket(xIndex, yIndex));
				isMouseIn = false;
				repaint();
			} catch (IOException e1) {
				e1.printStackTrace();
			}
		}

	}

	@Override
	public void mouseEntered(MouseEvent e) {
		isMouseIn = tile.getState() == TileState.EMPTY && true;
		repaint();
	}

	@Override
	public void mouseExited(MouseEvent e) {
		isMouseIn = false;
		repaint();
	}

	@Override
	public void onNextTurn() {
		isTurnNow = !isTurnNow;
	}
	
	@Override
	public void onGameStarted(boolean isTurnNow, TicTacToeClient client) {
		this.isTurnNow = isTurnNow;
		this.client = client;
	}

}
