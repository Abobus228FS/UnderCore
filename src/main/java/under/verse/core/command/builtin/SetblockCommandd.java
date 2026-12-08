package under.verse.core.command.builtin;

import under.verse.core.command.*;
import under.verse.core.UnderCore;
import under.verse.core.entity.Player;
import under.verse.core.Location;
import under.verse.core.Material;
import under.verse.core.world.Chunk;

public class SetblockCommandd implements CommandExecutor {

    public boolean onCommand(CommandSender sender, String label, String[] args) {
        ((Player)sender).getLocation().getWorld().getBlockAt(Integer.parseInt(args[0]), Integer.parseInt(args[1]), Integer.parseInt(args[2])).setType(Material.valueOf(args[3]));
        return true;
    }
}
