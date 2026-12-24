package dnd.beammaze;

import java.io.File;

import javax.swing.JFileChooser;

import dnd.beammaze.frame.GameFrame;

public class Launch {

	public static void main(String[] args) {
		JFileChooser chooser = new JFileChooser(".");
		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		
		int answer = chooser.showOpenDialog(null);
		if (answer == JFileChooser.APPROVE_OPTION) {
			// Get selected directory
			File directory = chooser.getSelectedFile();
			
			// List files that finish by .pzl in that directory
			File[] puzzleFiles = directory.listFiles((dir, name) -> name.endsWith(".pzl"));
			
			// Create frame and launch puzzle
			GameFrame frame = new GameFrame(puzzleFiles);
			frame.startGame();
		}
	}

}
