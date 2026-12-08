package under.verse.core.network.packet.play;

import java.io.*;
import java.net.*;
import under.verse.core.entity.Player;
import under.verse.core.event.EventManager;
import under.verse.core.event.player.PlayerJoinEvent;
import under.verse.core.network.packet.ClientboundPacket;
import under.verse.core.network.packet.NextPacket;
import under.verse.core.network.PacketSide;
import under.verse.core.network.NetworkStage;
import under.verse.core.network.NetworkManager;
import under.verse.core.network.DataOutStream;
import under.verse.core.Location;

public class ClientboundSpawnPlayerPacket extends ClientboundPacket {

    private Player player;
    
    public ClientboundSpawnPlayerPacket(Player player) {
        this.player = player;
    }

    public NextPacket write(DataOutStream out, NetworkManager manager) {
        out.writeVarint(player.getId());
        out.write(player.getUniqueId());
        Location location = player.getLocation();
        out.write(location.getX());
        out.write(location.getY());
        out.write(location.getZ());
        out.write((byte)(location.getYaw() * 256f / 360f));
        out.write((byte)(location.getPitch() * 256f / 360f));
        out.write((byte) 0xFF);
        return null;
    }
    public byte getId() {
        return 0x05;
    }
}
