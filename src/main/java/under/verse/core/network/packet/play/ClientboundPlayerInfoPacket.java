package under.verse.core.network.packet.play;

import java.io.*;
import java.net.*;
import under.verse.core.utils.LegacyToJson;
import under.verse.core.packet.VarIntReader;
import java.nio.charset.*;
import under.verse.core.utils.ByteBuilder;
import under.verse.core.network.packet.ClientboundPacket;
import under.verse.core.network.packet.NextPacket;
import under.verse.core.network.DataOutStream;
import under.verse.core.entity.Player;
import under.verse.core.network.NetworkManager;
import java.util.UUID;

public class ClientboundPlayerInfoPacket extends ClientboundPacket {

    private Player player;
    public ClientboundPlayerInfoPacket(Player player) { this.player = player; }
    
    public byte getId() {
        return 0x33;
    }
    
    public NextPacket write(DataOutStream out, NetworkManager manager) throws IOException {
        out.writeVarint(0);
        out.writeVarint(1);
        out.write(player.getUniqueId());
        out.write(player.getName());
        out.writeVarint(0);
        out.writeVarint(0);
        out.writeVarint((int) player.getPing());
        out.write(false);
        return null;
    }
}
