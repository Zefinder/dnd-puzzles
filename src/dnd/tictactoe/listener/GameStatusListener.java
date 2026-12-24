package dnd.tictactoe.listener;

import dnd.tictactoe.network.TicTacToeClient;

public interface GameStatusListener {
	
	void onGameStarted(boolean isTurnNow, TicTacToeClient client);
	
}
