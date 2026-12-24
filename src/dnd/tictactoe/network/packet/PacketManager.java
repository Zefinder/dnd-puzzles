package dnd.tictactoe.network.packet;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

import dnd.tictactoe.network.packet.toclient.SetTilePacket;
import dnd.tictactoe.network.packet.toclient.StartGamePacket;
import dnd.tictactoe.network.packet.toserver.AskSetTilePacket;

public class PacketManager {

	private final Map<Integer, Class<? extends Packet>> packetMap;
	private static final PacketManager instance = new PacketManager();

	private PacketManager() {
		packetMap = new HashMap<Integer, Class<? extends Packet>>();
		
		registerPacket(SetTilePacket.class);
		registerPacket(StartGamePacket.class);
		registerPacket(AskSetTilePacket.class);
	}
	
	private void registerPacket(Class<? extends Packet> packetClass) {
		try {
			packetMap.put(packetClass.getConstructor().newInstance().getPacketId(), packetClass);
		} catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException
				| NoSuchMethodException | SecurityException e) {
			e.printStackTrace();
		}		
	}

	public Packet getPacket(int packetId) throws InstantiationException, IllegalAccessException,
			IllegalArgumentException, InvocationTargetException, NoSuchMethodException, SecurityException {
		Class<? extends Packet> packetClass = packetMap.get(packetId);
		Packet packet = packetClass.getConstructor().newInstance();
		return packet;
	}

	public static PacketManager getInstance() {
		return instance;
	}
}
