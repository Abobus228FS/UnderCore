package under.verse.core.network.packet.play;

import java.io.IOException;
import under.verse.core.network.packet.ServerboundPacket;
import under.verse.core.network.DataInStream;
import under.verse.core.network.NetworkManager;
import under.verse.core.network.packet.NextPacket;
import under.verse.core.event.player.PlayerChatEvent;
import under.verse.core.event.player.PlayerCommandEvent;
import under.verse.core.event.EventManager;
import under.verse.core.entity.Player;
import under.verse.core.Logger;
import under.verse.core.UnderCore;

public class ServerboundChatPacket extends ServerboundPacket {

    public NextPacket read(DataInStream in, NetworkManager manager) throws IOException {
        as(manager.getPlayer(), in.read(String.class));
        return null;
    }
    public static void as(Player player, String msg) {
        if (msg.length() > UnderCore.getConfig().getInt("network.chat.max-message-length")) {
            player.kick("Слишком длинное сообщение");
            return;
        }
        if (!UnderCore.getConfig().getBoolean("network.chat.allow-illegal-characters")) for (char c : msg.toCharArray()) if (c < 32 || c == 127 || c == '§') {
            player.kick("Нелегальные символы в чате");
            return;
        }
        if (UnderCore.getConfig().getBoolean("network.chat.allow-commands") && msg.startsWith("/")) {
            Logger.getLogger().info(player.getName() + " Выполняет команду " + msg);
            EventManager.throwEvent(new PlayerCommandEvent(player, msg.substring(1)));
        }
        else EventManager.throwEvent(new PlayerChatEvent(player, msg));
    }
    
    public byte getId() {
        return 3;
    }
}
