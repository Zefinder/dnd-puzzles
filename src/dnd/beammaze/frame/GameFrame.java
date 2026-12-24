package dnd.beammaze.frame;

import java.awt.Dimension;
import java.io.File;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;

import dnd.beammaze.frame.panel.BoardPanel;
import dnd.beammaze.parser.BoardPanelBuilder;
import dnd.beammaze.parser.exception.TileParserException;

public class GameFrame extends JFrame implements EndTileListener {

	private static final int WAITING_TIME_MS = 1000;

	private String[] puzzleFiles;
	private int puzzleIndex;
	private boolean isEnding = false;

	private BoardPanel boardPanel;

	/**
	 * 
	 */
	private static final long serialVersionUID = 1390458487362690757L;

	public GameFrame(String[] puzzleFiles) {
		// Setting private attributes
		this.puzzleFiles = puzzleFiles;
		this.puzzleIndex = 0;

		// Set the frame in fullscreen without the bar
		this.setExtendedState(JFrame.MAXIMIZED_BOTH);
		this.setUndecorated(true);

		this.setVisible(false);
	}
	
	public GameFrame(File[] puzzleFiles) {
		String[] puzzleFileNames = new String[puzzleFiles.length];
		for (int i = 0; i < puzzleFiles.length; i++) {
			puzzleFileNames[i] = puzzleFiles[i].getAbsolutePath();
		}
		
		this.puzzleFiles = puzzleFileNames;
		this.puzzleIndex = 0;

		// Set the frame in fullscreen without the bar
		this.setExtendedState(JFrame.MAXIMIZED_BOTH);
		this.setUndecorated(true);

		this.setVisible(false);

	}

	/**
	 * Starts a new puzzle
	 * 
	 * @throws TileParserException if the puzzle file is malformed
	 * @throws IOException         if the file doesn't exist
	 */
	public void startNewPuzzle() throws IOException, TileParserException {
		// Remove everything from the frame
		this.getContentPane().removeAll();

		// Create the puzzle panel
		boardPanel = BoardPanelBuilder.createBoardPanel(new File(puzzleFiles[puzzleIndex++]));
		System.out.println("Starting board and creating file...");
		boardPanel.startBoard();

		// Add the frame as the end tile listener
		boardPanel.setEndTileListener(this);

		// Add board panel to frame (in a JScrollPane)
		JScrollPane scrollPane = new JScrollPane(boardPanel);
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
		scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
		
		this.add(scrollPane);
		
		System.out.println("Ready!\n");

		// Repaint frame
		this.validate();
		this.repaint();

		// If the frame is not visible, display it
		if (!this.isVisible()) {
			this.setVisible(true);
		}
		
		isEnding = false;
	}

	@Override
	public synchronized void onEndTileActivation() {
		if (!isEnding && boardPanel.isBoardEnded()) {
			isEnding = true;
			// The board is completed, can switch to a new one!
			// Set a thread that will do that 1s after completion
			new Thread(new Runnable() {

				@Override
				public void run() {
					long stime = System.currentTimeMillis();
					while (System.currentTimeMillis() - stime < WAITING_TIME_MS) {
						// Just waiting!
					}

					if (puzzleIndex != puzzleFiles.length) {
						JOptionPane.showMessageDialog(null, "Bravo ! On passe au suivant !", "Puzzle suivant",
								JOptionPane.INFORMATION_MESSAGE);
						try {
							startNewPuzzle();
						} catch (IOException | TileParserException e) {
							e.printStackTrace();
						}
					} else {
						JOptionPane.showMessageDialog(null, "Félicitations !", "Fin !", JOptionPane.INFORMATION_MESSAGE);
						endGame();
					}
				}
			}).start();
		}
	}
	
	public void startGame() {
		try {
			startNewPuzzle();
		} catch (IOException | TileParserException e) {
			e.printStackTrace();
		}
	}
	
	public void endGame() {
		this.dispose();
	}

}
