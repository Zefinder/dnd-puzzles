package dnd.beammaze.frame;

import java.awt.Dimension;
import java.io.File;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JScrollPane;

import dnd.beammaze.frame.panel.BoardPanel;
import dnd.beammaze.parser.BoardPanelBuilder;
import dnd.beammaze.parser.exception.TileParserException;

public class TestFrame extends JFrame implements EndTileListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = -1301507662077149700L;

	public TestFrame() throws IOException, TileParserException {
		this.setTitle("Test");
		this.setSize(800, 800);
		this.setLocationRelativeTo(null);
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		BoardPanel panel = BoardPanelBuilder.createBoardPanel(new File("./test2.pzl"));
		JScrollPane pane = new JScrollPane(panel);
		pane.getHorizontalScrollBar().setUnitIncrement(16);
		pane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
		pane.getVerticalScrollBar().setUnitIncrement(16);
		pane.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
		panel.setEndTileListener(this);
		panel.startBoard();
		this.add(pane);

		this.setVisible(false);
	}
	
	@Override
	public void onEndTileActivation() {
	}
	
	public void initFrame() {
		this.setVisible(true);
	}
	
	public static void main(String[] args) throws IOException, TileParserException {
		new TestFrame().initFrame();
	}

}
