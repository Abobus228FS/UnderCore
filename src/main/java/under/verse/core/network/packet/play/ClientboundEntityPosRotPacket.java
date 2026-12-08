package under.verse.core.network.packet.play;

import java.io.*;
import java.net.*;
import under.verse.core.entity.Entity;
import under.verse.core.event.EventManager;
import under.verse.core.event.player.PlayerJoinEvent;
import under.verse.core.network.packet.ClientboundPacket;
import under.verse.core.network.packet.NextPacket;
import under.verse.core.network.PacketSide;
import under.verse.core.network.NetworkStage;
import under.verse.core.network.NetworkManager;
import under.verse.core.network.DataOutStream;
import under.verse.core.Logger;
import under.verse.core.Location;

public class ClientboundEntityPosRotPacket extends ClientboundPacket {
    
    private final Entity entity;
    private final Location from;
    private final Location to;
    
    public ClientboundEntityPosRotPacket(Entity entity, Location to) {
        this.entity = entity;
        this.from = entity.getLocation().clone();
        this.to = to;
    }
    
    public NextPacket write(DataOutStream out, NetworkManager manager) {
        out.writeVarint(entity.getId());
        out.write((short) ((to.getX() - from.getX()) * 4096));
        out.write((short) ((to.getY() - from.getY()) * 4096));
        out.write((short) ((to.getZ() - from.getZ()) * 4096));
        out.write((byte) Math.floor(to.getYaw() * 256f / 360f));
        out.write((byte) Math.floor(to.getPitch() * 256f / 360f));
        out.write(true);
        return null;
    }
    public byte getId() {
        return 0x29;
    }
}
