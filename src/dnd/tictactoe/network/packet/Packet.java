package dnd.tictactoe.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public abstract class Packet {
	
	public void sendPacket(DataOutputStream outputStream) throws IOException {
		outputStream.writeInt(getPacketId());
		sendPacketData(outputStream);
		outputStream.flush();
	}
	
	protected abstract void sendPacketData(DataOutputStream outputStream) throws IOException;
	
	public abstract void reconstructPacket(DataInputStream inputStream) throws IOException;

	public abstract void processPacket(Object... args);
	
	public abstract int getPacketId();

}
