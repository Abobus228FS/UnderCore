package under.verse.core;

public enum ChatColor {
    BLACK('0', "30"),
    DARK_BLUE('1', "34"),
    GREEN('2', "32"),
    CYAN('3', "36"),
    DARK_RED('4', "31"),
    PURPLE('5', "35"),
    ORANGE('6', "38;2;255;170;0"),
    LIGHT_GRAY('7', "37"),
    GRAY('8', "90"),
    BLUE('9', "94"),
    LIME('a', "92"),
    LIGHT_BLUE('b', "96"),
    RED('c', "91"),
    PINK('d', "95"),
    YELLOW('e', "93"),
    WHITE('f', "97");
    
    private final char legacyColor;
    private final String ansi;
    
    ChatColor(char legacyColor, String ansi) {
        this.legacyColor = legacyColor;
        this.ansi = ansi;
    }
    public String getColor() { return null; }
    public char getLegacyColor() { return legacyColor; }
    
    @Override
    public String toString() { return "§" + legacyColor; }
    
    public static ChatColor byLegacy(char c) {
        for (ChatColor col : values()) if (col.legacyColor == c || col.legacyColor == (char)(c + 32)) return col;
        return null;
    }
    
    public String toAnsi() { return "\u001B[" + ansi + "m"; }
    
    public static enum ChatStyle {
    
        OBFUSCATED('k'),
        BOLD('l'),
        STRIKETHROUGH('m'),
        UNDERLINED('n'),
        ITALIC('o'),
        RESET('r'),
        HEX('x');
        
        private final char code;
    
        ChatStyle(char code) {
            this.code = code;
        }
        public char getCode() { return code; }
    
        @Override
        public String toString() { return "§" + code; }
        
        public boolean isValid() { return ordinal() <= 4; }
            
    }
}
