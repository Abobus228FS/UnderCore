package under.verse.core;

import under.verse.core.entity.Player;
import under.verse.core.command.ConsoleSender;
import under.verse.core.plugin.Scheduler;
import under.verse.core.plugin.PluginManager;
import under.verse.core.network.packet.play.*;
import under.verse.core.network.NetworkManager;
import under.verse.core.config.ConfigurationFile;

import java.util.List;
import java.util.Set;
import java.util.Arrays;
import java.util.Scanner;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.concurrent.*;
import java.io.*;
import java.io.File;
import java.io.InputStream;
import java.nio.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.management.ManagementFactory;
import java.net.*;
import java.nio.charset.StandardCharsets;

public final class UnderCore {
    private static final long startTime = System.currentTimeMillis();
    public static final HashMap<Player, Material> testMap = new HashMap<>();
    private static ConfigManager serverProperties;
    private static final ConsoleSender console;
    private static final CopyOnWriteArraySet<Player> players = new CopyOnWriteArraySet<>();
    private static final CopyOnWriteArraySet<World> worlds = new CopyOnWriteArraySet<>();
    private static volatile boolean cancelled = false;
    private static final UnderCore instance = new UnderCore();
    private static final HashMap<Flag, Object> flagMap = new HashMap<>();
    private static ConfigurationFile undercoreYml;
    private static final Thread hook = new Thread(() -> {
            if (cancelled) Runtime.getRuntime().halt(0);
            cancelled = true;
            UnderCore.shutdown();
        });
    
    static {
        try {
            /*ReflectionFactory rf = ReflectionFactory.getReflectionFactory();
            Constructor objConstructor = Object.class.getDeclaredConstructor();
            Constructor constructor = rf.newConstructorForSerialization(ConsoleSender.class, objConstructor);
            console = (ConsoleSender) constructor.newInstance();*/
            Field f = ConsoleSender.class.getDeclaredField("instance");
            f.setAccessible(true);
            console = (ConsoleSender) f.get(null);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    
    private UnderCore() {}
    
    public static void main(String[] startArgs) throws Throwable {
        undercoreYml = new ConfigurationFile(new File("undercore.yml"));
        recognizeArgs(startArgs);
        InputStream in = UnderCore.class.getResourceAsStream("/native/libundercore.so");
        Path tempPath = Files.createTempFile("undercore_", ".txt");
        tempPath.toFile().deleteOnExit();
        Files.copy(in, tempPath, StandardCopyOption.REPLACE_EXISTING);
        System.load(tempPath.toFile().getAbsolutePath());
        serverProperties = new ConfigManager();
        Logger.getLogger().debug("Включён дебаг-мод!");
        Runtime.getRuntime().addShutdownHook(hook);
        under.verse.core.event.EventManager.registerListener(new under.verse.core.event.player.TestEventer());
        PluginManager.loadAllPlugins();
        /*Scanner scanner = new Scanner(System.in);
        new Thread(() -> {
            while (scanner.hasNextLine()) {
                String input = scanner.nextLine();
                String[] inputCommand = input.split(" ");
                String command = inputCommand[0];
                String[] args = Arrays.copyOfRange(inputCommand, 1, inputCommand.length);
                CommandManager.runCommand(console, command, args);
            }
            scanner.close();
        }).start();*/
        Class.forName(NetworkManager.class.getName());
        Class.forName(Ticker.class.getName());
        Logger.getLogger().info("Закончено (" + String.format("%.3f", (double)(System.currentTimeMillis() - startTime) / 1000.0).replace(',', '.') + "s)! Для помощи, напишите \"help\"");
    }
    
    public static ConfigManager getServerProperties() { return serverProperties; }
    public static ConfigurationFile getConfig() { return undercoreYml; }
    
    public static UnderCore get() { return instance; }
    
    public static void broadcastMessage(String msg) {
        Logger.getLogger().info(msg);
        for (Player player : players) {
            player.sendMessage(msg);
        }
    }
    
    public static void shutdown() {
        cancelled = true;
        Logger.getLogger().info("Выключение...");
        for (Player player : players) player.kick("Выключение");
        PluginManager.unloadAllPlugins();
        hook.run();
    }
    
    public static World getWorld(String world) {
        for (World w : worlds) if (w.getName().equals(world)) return w;
        return null;
    }
    public static Set<World> getWorlds() { return worlds; }
    
    public static ConsoleSender getConsoleSender() { return console; }
    
    public static Player getPlayerExact(String pl) { for (Player p : players) if (p.getName().equals(pl)) return p; return null; }
    
    @Override
    public String toString() { return "UnderCore"; }
    
    public static <T> T getFlag(Flag flag, Class<T> type) {
        if (flag.getType() != getFlag0(type)) throw new IllegalArgumentException("Тип " + flag.getType().getName() + " не может быть сконвертирован в " + type.getName());
        Object obj = flagMap.get(flag);
        if (obj == null) {
            obj = flag.getDefaultValue();
            flagMap.put(flag, obj);
        }
        return (T) obj;
    }
    private static Class<?> getFlag0(Class<?> t) {
        return switch (t.getName()) {
            case "java.lang.Boolean" -> boolean.class;
            case "java.lang.Integer" -> int.class;
            case "java.lang.Long" -> long.class;
            case "java.lang.Double" -> double.class;
            case "java.lang.Float" -> float.class;
            case "java.lang.Byte" -> byte.class;
            case "java.lang.Short" -> short.class;
            case "java.lang.Character" -> char.class;
            default -> t;
        };
    }
    private static void recognizeArgs(String[] args) {
      /*  List<String> inputArgs = ManagementFactory.getRuntimeMXBean().getInputArguments();
        boolean nativeAccess = inputArgs.stream().anyMatch(a -> a.startsWith("--enable-native-access"));
        boolean addOpens = inputArgs.stream().anyMatch(a -> a.startsWith("--add-opens=java.base/java.lang=ALL-UNNAMED"));

        if (!(nativeAccess && addOpens)) {
            String javaBin = ProcessHandle.current().info().command().orElse("java");
            String currentJar = new File(UnderCore.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI()).getPath();
            List<String> command = new ArrayList<>();
            command.add(javaBin);
            if (!nativeAccess) command.add("--enable-native-access=ALL-UNNAMED");
            if (!addOpens) command.add("--add-opens=java.base/java.lang=ALL-UNNAMED");
            command.addAll(inputArgs);
            command.add("-jar");
            command.add(currentJar);
            command.addAll(List.of(args));

            Process process = new ProcessBuilder(command)
                    .inheritIO()
                    .start();

            System.exit(process.waitFor());
        }*/
        for (String arg : args) {
            String[] splittedArg = arg.split("=", 2);
            boolean hasVal = splittedArg.length > 1;
            Flag f = switch (splittedArg[0]) {
                    case "--debug" -> Flag.DEBUG;
                    case "--version" -> Flag.DEBUG;
                    default -> null;
                };
            if (f == null) {
                Logger.getLogger().warning("Получен неизвестный флаг \"" + arg + "\", пропускаю его");
                continue;
            }
            flagMap.put(f, recognizeArgs(f, hasVal ? splittedArg[1] : null));
        }
    }
    private static Object recognizeArgs(Flag flag, String arg) {
        if (arg != null) return switch (flag.getType().getName()) {
            case "boolean" -> Boolean.parseBoolean(arg);
            case "double" -> Double.parseDouble(arg);
            case "float" -> Float.parseFloat(arg);
            case "short" -> Short.parseShort(arg);
            case "int" -> Integer.parseInt(arg);
            case "long" -> Long.parseLong(arg);
            case "byte" -> Byte.parseByte(arg);
            case "char" -> arg.charAt(0);
            case "java.lang.String" -> arg;
            default -> null;
        };
        return flag.getValue();
    }
    public static Scheduler getScheduler() { return new Scheduler(); }
    
    public static Set<Player> getOnlinePlayers() { return Set.copyOf(players); }
    
    @Override
    public boolean equals(Object obj) { return obj instanceof UnderCore; }
    
    @Override
    public int hashCode() { return 0; }
}
