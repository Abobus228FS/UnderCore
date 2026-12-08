package under.verse.core.command;

import java.util.Arrays;

public interface CommandSender {
    public boolean hasPermission(String permission);
    public void sendMessage(String msg);
    public default void runCommand(String str) {
        String line = str.trim();
        String[] command = line.split(" ");
        CommandManager.runCommand(this, command[0], command.length <= 1 ? new String[0] : Arrays.copyOfRange(command, 1, command.length));
    }
}
