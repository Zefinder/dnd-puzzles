package dnd.fliptiles.frame;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

import dnd.fliptiles.logic.Tile;

public class TilePanel extends JPanel implements MouseListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = -3753875561838100876L;


	protected static final TileReader TILE_READER = TileReader.getInstance();
	protected static final String TILE_IMAGE_NAME = "%s_%s";
	protected static final String LIT = "lit";
	protected static final String UNLIT = "unlit";

	protected final Tile tile;
	protected final String tileBaseName;
	protected BufferedImage tileImage;

	protected boolean tileLit = false;

	/**
	 * This creates a new tile panel. It requires a tile AND the associated tile
	 * name WITHOUT the _lit/unlit and .jpg
	 * 
	 * @param tile
	 * @param tileName
	 */
	public TilePanel(Tile tile, String tileBaseName) {
		this.tile = tile;
		this.tileBaseName = tileBaseName;

		this.tileLit = this.tile.getState() == 1;
		String litString = tileLit ? LIT : UNLIT;
		this.tileImage = TILE_READER.getTile(String.format(TILE_IMAGE_NAME, tileBaseName, litString));

		this.tile.setTilePanel(this);
		this.addMouseListener(this);
	}

	// Panel with image size (100x100)
	@Override
	public Dimension getPreferredSize() {
		return new Dimension(tileImage.getWidth(), tileImage.getHeight());
	}

	@Override
	public Dimension getMinimumSize() {
		return getPreferredSize();
	}

	@Override
	public Dimension getMaximumSize() {
		return getPreferredSize();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if (tileImage == null) {
			System.out.println(this);
			System.exit(1);
		}

		Graphics2D g2 = (Graphics2D) g;
		g2.drawImage(tileImage, 0, 0, null);
	}

	/**
	 * Updates the panel forcing it to repaint if tile state changed
	 */
	public void updatePanel() {
		if (tileLit != tile.isLit()) {
			// Save new state
			tileLit = tile.isLit();
			
			// Change tile lit string and repaint
			String litString = tile.isLit() ? LIT : UNLIT;
			tileImage = TILE_READER.getTile(String.format(TILE_IMAGE_NAME, tileBaseName, litString));
		}

		this.repaint();
	}

	@Override
	public void mouseClicked(MouseEvent e) {
	}

	@Override
	public void mousePressed(MouseEvent e) {
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		// Enable tile 
		tile.enableTile();
	}

	@Override
	public void mouseEntered(MouseEvent e) {
	}

	@Override
	public void mouseExited(MouseEvent e) {
	}

}
