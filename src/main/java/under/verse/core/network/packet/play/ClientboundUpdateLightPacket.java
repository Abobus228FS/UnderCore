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

public class ClientboundUpdateLightPacket extends ClientboundPacket {
    
    private final Chunk c;
    
    public byte getId() {
        return 0x24;
    }
    
    public ClientboundUpdateLightPacket(Chunk c) {
        this.c = c;
    }
    
    public NextPacket write(DataOutStream out, NetworkManager manager) {
        out.writeVarint(c.getX());
        out.writeVarint(c.getZ());
        out.writeVarint(0x3FFFF);
        out.writeVarint(0);
        out.writeVarint(0);
        out.writeVarint(0x3FFFF);

        byte[] fullBright = new byte[2048];
        java.util.Arrays.fill(fullBright, (byte) 0xFF);

        for (int i = 0; i < 18; i++) {
            out.writeVarint(2048);
            out.write(fullBright);
        }
        return null;
    }
}
