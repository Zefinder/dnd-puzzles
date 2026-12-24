package dnd.beammaze.frame.panel;

import javax.swing.JPanel;

import dnd.beammaze.frame.EndTileListener;
import dnd.beammaze.logic.Board;

public class BoardPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8070105923597016975L;

	private Board board;

	public BoardPanel(Board board) {
		this.board = board;
	}

	/**
	 * Starts board and start completion checker
	 */
	public void startBoard() {
		board.initBoard();
	}
	
	/**
	 * Sets the listener to check for the board's completion
	 * 
	 * @param endTileListener the listener
	 */
	public void setEndTileListener(EndTileListener endTileListener) {
		board.setEndTileListener(endTileListener);
	}
	
	public boolean isBoardEnded() {
		return board.isBoardCompleted();
	}

}
