package under.verse.core.command;

import under.verse.core.Logger;

public class ConsoleSender implements CommandSender {
    
    private static final ConsoleSender instance = new ConsoleSender();
    
    private ConsoleSender() {}
    
    @Override
    public boolean hasPermission(String permission) { return true; }
    
    @Override
    public void sendMessage(String msg) { Logger.getLogger().info(msg); }
    
    @Override
    public String toString() { return "ConsoleSender"; }
    
    @Override
    public int hashCode() { return 0; }
    
    @Override
    public boolean equals(Object b) { return b instanceof ConsoleSender; }
}
