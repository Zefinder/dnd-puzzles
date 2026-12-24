package dnd.tictactoe.listener;

import java.util.HashSet;
import java.util.Set;

import dnd.tictactoe.network.TicTacToeClient;

public class ListenerManager {

	private static final ListenerManager instance = new ListenerManager();
	private final Set<GameStatusListener> gameStatusListeners;
	private final Set<TurnListener> turnListeners;

	private ListenerManager() {
		gameStatusListeners = new HashSet<GameStatusListener>();
		turnListeners = new HashSet<TurnListener>();
	}

	public void registerGameStatusListener(GameStatusListener listener) {
		gameStatusListeners.add(listener);
	}

	public void registerTurnListener(TurnListener listener) {
		turnListeners.add(listener);
	}

	public void notifyGameStarted(boolean isTurnNow, TicTacToeClient client) {
		gameStatusListeners.forEach(listener -> listener.onGameStarted(isTurnNow, client));
	}

	public void notifyNextTurn() {
		turnListeners.forEach(listener -> listener.onNextTurn());
	}
	
	public static ListenerManager getInstance() {
		return instance;
	}
}
