package under.verse.core.plugin;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import under.verse.core.Logger;
import under.verse.core.config.ConfigurationFile;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.lang.reflect.Method;

public final class PluginManager {
    
    private static final CopyOnWriteArrayList<Plugin> pluginList = new CopyOnWriteArrayList<>();
    private static final PluginManager instance = new PluginManager();
    private static final Logger logger = Logger.getLogger("PluginManager");
    
    public static void loadAllPlugins() {
        try {
        File dir = new File("plugins");
        if (!dir.exists()) dir.mkdir();
        if (!dir.isDirectory()) {
            logger.fatal("plugins не является директорией!");
            return;
        }
        File[] jars = dir.listFiles();
        if (jars == null) return;
        for (File file : jars) {
            if (!file.isFile() || !file.getName().endsWith(".jar")) continue;
            file = PluginRemapper.get().remap(file);
            URL url = file.toURI().toURL();
            try {
            URLClassLoader loader = new URLClassLoader(new URL[] { url });
                InputStream dis = loader.getResourceAsStream("undercore.yml");
                if (dis == null) dis = loader.getResourceAsStream("plugin.yml");
                if (dis == null) throw new IllegalStateException("В плагине нет ни undercore.yml ни plugin.yml!");
                ConfigurationFile yp = new ConfigurationFile(dis);
                String name = yp.getString("name");
                String description = yp.getString("description");
                String mainPath = yp.getString("main");
                Class<?> main = loader.loadClass(mainPath);
                JavaPlugin javaPlugin = (JavaPlugin) main.getDeclaredConstructor().newInstance();
                Plugin pluginInstance = new Plugin(javaPlugin, name, description, loader);
                pluginInstance.getHandle().onEnable();
                pluginInstance.getLogger().info("Плагин успешно загружен");
                pluginList.add(pluginInstance);
            } catch (Throwable t) {
                if (t instanceof VirtualMachineError) Runtime.getRuntime().halt(1);
                logger.error(t);
            }
            }
        } catch (Throwable t) { t.printStackTrace(); }
    }
    private PluginManager() {}
    public static PluginManager get() {
        return instance;
    }
    public static Plugin[] getAllPlugins() {
        return pluginList.toArray(new Plugin[0]);
    }
    public static void unloadAllPlugins() {
        for (Plugin plugin : pluginList) {
            try {
                plugin.getHandle().onDisable();
                plugin.getLoader().close();
                plugin.getLogger().info("Успешное выключение плагина");
            } catch (Exception e) { e.printStackTrace(); }
        }
    }
}
