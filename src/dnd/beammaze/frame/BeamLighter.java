package dnd.beammaze.frame;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import dnd.beammaze.logic.Tile;

public class BeamLighter implements Runnable {

	private static final BeamLighter instance = new BeamLighter();
	private static final int BEAM_WAIT_MS = 250;

	private AtomicBoolean isRunning;
	private AtomicBoolean mustStop;
	private Queue<Tile> tilesToProcess;

	/**
	 * Thread running at some speed to update times to make as if the beam was
	 * progressive
	 */
	private BeamLighter() {
		tilesToProcess = new ConcurrentLinkedQueue<Tile>();
		isRunning = new AtomicBoolean(false);
		mustStop = new AtomicBoolean(false);
	}

	public boolean isAlive() {
		return isRunning.get();
	}

	/**
	 * Stops the execution and blocks until the thread is dead! Also clears the queue
	 */
	public void stopExecution() {
		mustStop.set(true);
		while (isRunning.get())
			;
	}

	/**
	 * Launches the thread with tile starting time
	 * 
	 * @param tile the starting tile
	 */
	public void launchBeam(Tile tile) {
		tilesToProcess.add(tile);
		new Thread(this).start();
	}
	
	public void addTileToRunningBeam(Tile tile) {
		// Stop the execution to be sure that the thread is stopped
		mustStop.set(true);
		while (isRunning.get())
			;
		
		// Add the tile to process
		tilesToProcess.add(tile);
		
		// Launch new thread
		new Thread(this).start();
	}

	@Override
	public void run() {
		// Init atomic values
		isRunning.set(true);
		mustStop.set(false);

		List<Tile> nextTiles = new ArrayList<Tile>();

		// If there is a tile to process then process (iff still have the access)
		while (!tilesToProcess.isEmpty()) {
			// Wait for 0.5s
			long stime = System.currentTimeMillis();
			while (!mustStop.get() && System.currentTimeMillis() - stime < BEAM_WAIT_MS) {
				// Just waiting!
			}

			// Check if must stop, else go update (should be fast anyways)
			if (mustStop.get()) {
				break;
			}

			// For each tile in the queue, update them
			// If they become lit, then put open neighbours in the list
			while (!tilesToProcess.isEmpty()) {
				Tile tile = tilesToProcess.poll();
				tile.update();
				if (tile.isLitOutput()) {
					// Tile is lit!
					for (Tile nextTile : tile.getOutputLitNeighbourTiles()) {
						if (nextTile != null) {
							nextTiles.add(nextTile);
						}
					}
				}
			}

			// Transfer list to queue once queue is empty
			tilesToProcess.addAll(nextTiles);
			nextTiles.clear();
		}

		isRunning.set(false);
	}

	public static BeamLighter getInstance() {
		return instance;
	}

}
