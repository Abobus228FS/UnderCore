package under.verse.core.plugin;

import under.verse.core.Logger;
import java.net.URLClassLoader;

public class Plugin {
    private final String name;
    private final String description;
    private final Logger logger;
    private final JavaPlugin plugin;
    private final URLClassLoader loader;
    public Plugin(JavaPlugin plugin, String name, String description, URLClassLoader loader) {
        plugin.setParent(this);
        this.plugin = plugin;
        this.name = name;
        this.description = description;
        this.logger = Logger.getLogger(name);
        this.loader = loader;
    }
    
    public final Logger getLogger() {
        return logger;
    }
    public final JavaPlugin getHandle() {
        return plugin;
    }
    public final String getName() {
        return name;
    }
    public URLClassLoader getLoader() { return loader; }
}
