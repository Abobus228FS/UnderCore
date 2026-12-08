package under.verse.core.network.packet.play;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import under.verse.core.network.packet.ServerboundPacket;
import under.verse.core.network.DataInStream;
import under.verse.core.network.NetworkManager;
import under.verse.core.network.packet.NextPacket;
import under.verse.core.event.block.BlockPlaceEvent;
import under.verse.core.world.Chunk;
import under.verse.core.event.EventManager;
import under.verse.core.entity.Player;
import under.verse.core.World;
import under.verse.core.Material;
import under.verse.core.Location;
import under.verse.core.block.*;

public class ServerboundPlayerBlockPlacementPacket extends ServerboundPacket {

    public NextPacket read(DataInStream in, NetworkManager manager) throws IOException {
        Location loc = in.read(Location.class);
        BlockFace face = BlockFace.get(in.read(byte.class));
        Player player = manager.getPlayer();
        EventManager.throwEvent(new BlockPlaceEvent(player, player.getLocation().getWorld().getBlockAt(loc), under.verse.core.UnderCore.testMap.getOrDefault(manager.getPlayer(), Material.STONE), face, new ClickLocation(in.read(float.class), in.read(float.class), in.read(float.class))));
        in.skip(1);
        return null;
    }
    
    public byte getId() {
        return 0x29;
    }
}
