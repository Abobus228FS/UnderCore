package under.verse.core.boss;

import under.verse.core.DyeColor;
import under.verse.core.ChatColor;

public enum BarColor {
    PINK(DyeColor.PINK, null),//ChatColor.LIGHT_PURPLE),
    BLUE(DyeColor.BLUE, ChatColor.BLUE),
    RED(DyeColor.RED, ChatColor.RED),
    GREEN(DyeColor.LIME, ChatColor.GREEN),
    YELLOW(DyeColor.YELLOW, ChatColor.YELLOW),
    PURPLE(DyeColor.PURPLE, null),//ChatColor.DARK_PURPLE),
    WHITE(DyeColor.WHITE, ChatColor.WHITE);
    
    private final DyeColor dyeColor;
    private final ChatColor chatColor;
    
    BarColor(DyeColor dyeColor, ChatColor chatColor) { this.dyeColor = dyeColor; this.chatColor = chatColor; }
    public DyeColor getDyeColor() { return dyeColor; }
    public ChatColor getChatColor() { return chatColor; }
}
