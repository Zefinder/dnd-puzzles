package dnd.tictactoe;

import java.io.IOException;
import java.net.UnknownHostException;

import dnd.tictactoe.frame.InitGameFrame;

public class Launch {

	public static void main(String[] args) throws UnknownHostException, IOException {
		InitGameFrame frame = new InitGameFrame();
		frame.initFrame();
	}

}
