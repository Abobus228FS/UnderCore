package under.verse.core.utils;

import under.verse.core.ChatColor;

public class Component {

    private final StringBuilder sb = new StringBuilder("");
    private String text;
    private String color;
    private boolean b = false;
    private byte boolFlags;
    private static final ChatColor.ChatStyle[] style = ChatColor.ChatStyle.values();
    
    private String toAppend() {
        StringBuilder sbb = new StringBuilder();
        sbb.append("{\"text\":\"").append(text == null ? "" : text).append("\"");
        if (color != null) sbb.append(",\"color\":\"").append(color).append("\"");
        for (int i = 0; i <= 4; i++) if ((boolFlags & (0b1000_0000 >>> i)) != 0) sbb.append(",\"").append(style[i].name().toLowerCase()).append("\":true");//я обманул электорат
        sbb.append("}").append(b ? "," + sb : "");
        return sbb.toString();
    }
    
    @Override
    public String toString() { return "[" + toAppend() + "]"; }
    public Component color(ChatColor colorr) { this.color = colorr.getColor(); return this; }
    public Component text(String text) { this.text = text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\t", "\\t").replace("\b", "\\b").replace("\r", "\\r").replace("\f", "\\f"); return this; }
    
    public Component style(ChatColor.ChatStyle... styles) {
        byte flags = 0;
        for (ChatColor.ChatStyle style : styles)
            if (style != null && style.isValid()) flags |= 0b1000_0000 >>> style.ordinal();
            else throw new IllegalArgumentException("Невозможно записать " + style + " как булевый флаг");
        this.boolFlags = flags;
        return this;
    }
    
    
    public Component append(Component component) {
        if (b) sb.append(",");
        sb.append(component.toAppend());
        b = true;
        return this;
    }
}
