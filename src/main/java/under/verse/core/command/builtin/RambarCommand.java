package under.verse.core.command.builtin;

import under.verse.core.command.*;
import under.verse.core.boss.*;
import under.verse.core.entity.Player;
import under.verse.core.UnderCore;

public class RambarCommand extends BuiltinCommand {
    
    private static final BossBar bar = new BossBar(BarColor.GREEN, BarStyle.SOLID);
    private static final double total = Runtime.getRuntime().maxMemory();
    
    static {
        UnderCore.getScheduler().runTaskTimer(() -> {
            bar.setName("ОЗУ: " + ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576) + " / " + (total / 1048576) + " MB");
            bar.setProgress((float) ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / total));
        }, 20L, 20L);
    }
    
    boolean onBuiltinCommand(CommandSender sender, String label, String[] args) {
        if (args.length < 1 && !(sender instanceof Player player)) {
            sender.sendMessage("§cНужен игрок для выполнения данной команды");
            return true;
        }
        if (args.length >= 1) {
            Player p = UnderCore.getPlayerExact(args[0]);
            if (p != null) {
                bar.addPlayer(p);
                p.sendMessage("§aВы добавлены в rambar!");
                sender.sendMessage("§aИгрок " + p.getName() + " был добавлен в rambar!");
            }
            else sender.sendMessage("§cИгрок не найден");
            return true;
        } else {
            if (!(sender instanceof Player player)) return true;//не думаю что сюда дойдет
            bar.addPlayer(player);
            player.sendMessage("§aВы добавлены в rambar!");
        }
        return true;
    }
}
