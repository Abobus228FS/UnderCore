package under.verse.core.command.builtin;

import under.verse.core.command.*;
import under.verse.core.UnderCore;
import under.verse.core.entity.Entity;
import under.verse.core.entity.Player;

import java.util.concurrent.ThreadLocalRandom;
import java.util.Set;

abstract class BuiltinCommand implements CommandExecutor {
    public final boolean onCommand(CommandSender sender, String label, String[] args) {
        if (!sender.hasPermission("undercore.command." + label)) return false;
        return this.onBuiltinCommand(sender, label, args);
    }
    abstract boolean onBuiltinCommand(CommandSender var1, String var2, String[] var3);
    static Set<? extends Entity> getEntities(CommandSender sender, String arg) {
        return switch (arg) {
            case "@r", "@p", "@a" -> getPlayers(sender, arg);
            default -> null;//непридумал ладно похуй потом щас поздно
        };
    }
    static Set<Player> getPlayers(CommandSender sender, String arg) {
        return switch (arg) {
            case "@r" -> {
                    Player[] players = UnderCore.getOnlinePlayers().toArray(new Player[0]);
                    if (players.length > 0) yield Set.of(players[ThreadLocalRandom.current().nextInt(players.length)]);
                    else yield Set.of();
                }
            case "@a" -> UnderCore.getOnlinePlayers();
            case "@p" -> {
                    if (!(sender instanceof Player player)) yield null;
                    Player nearest = null;
                    double distance = Double.MAX_VALUE;
                    for (Player maybe : UnderCore.getOnlinePlayers()) if (distance > maybe.getLocation().distanceSquared(player.getLocation())) {
                        distance = maybe.getLocation().distanceSquared(player.getLocation());
                        nearest = maybe;
                    }
                    if (nearest == null) yield null;
                    yield Set.of(nearest);
                }
            default -> null;//непридумал ладно похуй потом щас поздно
        };
    }
}
