package under.verse.core.event.player;

import under.verse.core.event.*;
import under.verse.core.event.block.*;
import under.verse.core.entity.Player;
import under.verse.core.World;
import under.verse.core.NamespaceKey;
import under.verse.core.Material;
import under.verse.core.Location;
import under.verse.core.utils.ByteBuilder;
import under.verse.core.command.CommandManager;
import under.verse.core.network.NetworkManager;
import under.verse.core.network.packet.play.*;
import under.verse.core.utils.Component;
import under.verse.core.UnderCore;

public class TestEventer implements Listener {
    @EventHandler
    public void onPM(BlockBreakEvent event) {
        if (event.getBlock().getType() != Material.STONE) return;
        event.setCancelled(true);
        event.getPlayer().sendMessage("не ломакай каменюга");
    }
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        NetworkManager con = event.getPlayer().connection;
        World w = event.getPlayer().getLocation().getWorld();
        con.send(new ClientboundPlayerPositionAndLookPacket(new Location(UnderCore.getWorld("world"), 8.0, 255.0, 8.0, 0.0f, 0.0f)));
        con.send(new ClientboundDeclareCommandsPacket(CommandManager.getAllCommands()));
        for (int x = -5; x <= 5; x++)
          for (int z = -5; z <= 5; z++) {
                under.verse.core.world.Chunk c = w.getChunk(x, z);
                con.send(new ClientboundChunkDataPacket(c, x, z));
                con.send(new ClientboundUpdateLightPacket(c));
            }
        con.send(new ClientboundUpdateViewPositionPacket(w.getChunk(0, 0)));
        for (Player p : UnderCore.getOnlinePlayers()) {
            p.connection.send(new ClientboundPlayerInfoPacket(event.getPlayer()));
            if (p == event.getPlayer()) continue;
            con.send(new ClientboundPlayerInfoPacket(p));
            con.send(new ClientboundSpawnPlayerPacket(p));
            p.connection.send(new ClientboundSpawnPlayerPacket(event.getPlayer()));
        }
    }
}
