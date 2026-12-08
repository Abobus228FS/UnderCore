package under.verse.core.network.packet.play;

import java.io.*;
import java.net.*;
import under.verse.core.utils.Component;
import under.verse.core.packet.VarIntReader;
import java.nio.charset.*;
import under.verse.core.utils.ByteBuilder;
import under.verse.core.network.packet.ClientboundPacket;
import under.verse.core.network.packet.NextPacket;
import under.verse.core.network.DataOutStream;
import under.verse.core.network.NetworkManager;

public class ClientboundKickPacket extends ClientboundPacket {
    
    private final Component msg;
    
    public ClientboundKickPacket(String msg) {
        this.msg = new Component().text(msg);
    }
    public ClientboundKickPacket(Component msg) {
        this.msg = msg;
    }
    public byte getId() {
        return 26;
    }
    public NextPacket write(DataOutStream out, NetworkManager manager) throws IOException {
        out.write(msg);
        return null;
    }
}
