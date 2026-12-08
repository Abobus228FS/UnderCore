package under.verse.core.command.builtin;

import under.verse.core.command.*;
import under.verse.core.boss.*;
import under.verse.core.entity.Player;
import under.verse.core.UnderCore;

public class HelpCommand extends BuiltinCommand {
    
    boolean onBuiltinCommand(CommandSender sender, String label, String[] args) {
        if (args.length < 1) return onBuiltinCommand(sender, label, new String[] { "help" });
        Command command = CommandManager.get().getRegisteredCommand(args[0]);
        if (command == null) {
            sender.sendMessage("§cКоманда " + args[0] + " не найдена!");
            return true;
        }
        sender.sendMessage("§eКоманда §6" + args[0] + "§e:");
        sender.sendMessage("лабел или лабрадор: " + command.getLabel() + " больше хз");
        return true;
    }
}
