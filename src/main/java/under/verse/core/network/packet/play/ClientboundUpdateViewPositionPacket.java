package under.verse.core.network.packet.play;

import java.io.*;
import java.net.*;
import under.verse.core.utils.*;
import under.verse.core.packet.VarIntReader;
import java.nio.charset.StandardCharsets;
import under.verse.core.utils.ByteBuilder;
import under.verse.core.network.packet.ClientboundPacket;
import under.verse.core.network.packet.NextPacket;
import under.verse.core.network.DataOutStream;
import under.verse.core.network.NetworkManager;
import under.verse.core.world.Chunk;

public class ClientboundUpdateViewPositionPacket extends ClientboundPacket {
    
    private final Chunk c;
    
    public byte getId() {
        return 0x40;
    }
    
    public ClientboundUpdateViewPositionPacket(Chunk c) {
        this.c = c;
    }
    
    public NextPacket write(DataOutStream out, NetworkManager manager) {
        out.writeVarint(c.getX());
        out.writeVarint(c.getZ());
        return null;
    }
}
