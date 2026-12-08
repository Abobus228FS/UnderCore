package under.verse.core;

import java.util.concurrent.ConcurrentHashMap;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.io.PrintWriter;
import java.io.PrintStream;
import java.io.StringWriter;
import java.io.File;
import java.io.FileOutputStream;
import under.verse.core.command.CommandManager;
import java.util.Arrays;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class Logger extends PrintStream implements Comparable<Logger> {
    
    private static final PrintStream out = System.out;
    private static final Logger logger = new Logger();
    private static final ConcurrentHashMap<String, Logger> map = new ConcurrentHashMap<>();
    private final String name;
    private static volatile boolean b = false;
    private static final FileOutputStream file;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern(UnderCore.getConfig().getString("logging.format"));
    private static final boolean debug = UnderCore.getFlag(Flag.DEBUG, boolean.class);
    private static final Pattern colorPattern = Pattern.compile("§([0-9A-Fa-f])");
    private static final Pattern hexColorPattern = Pattern.compile("§[xX]§([0-9A-Fa-f])§([0-9A-Fa-f])§([0-9A-Fa-f])§([0-9A-Fa-f])§([0-9A-Fa-f])§([0-9A-Fa-f])");
    
    static {
        System.setOut(logger);
        try {
            File filee = new File("logs/latest.log");
            filee.getParentFile().mkdirs();
            file = new FileOutputStream(filee);

        } catch (FileNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
        Thread.startVirtualThread(() -> {
            while (true) {
                Scanner.write(read());
            }
        });
    }
    private static native char read();
    
    public void info(String text) { print0(0, text); }
    public void warning(String text) { print0(33, text); }
    public void error(String text) { print0(91, text); }
    public void debug(String text) { if (debug) print0(92, text); }
    public void fatal(String text) {
        print0(31, text);
        if (!b) UnderCore.shutdown();
    }
    public void info(Throwable t) { for (String str : getTrace(t)) info(str); }
    public void warning(Throwable t) { for (String str : getTrace(t)) warning(str); }
    public void error(Throwable t) { for (String str : getTrace(t)) error(str); }
    public void fatal(Throwable t) {
        b = true;
        for (String str : getTrace(t)) fatal(str);
        UnderCore.shutdown();
    }
    public void debug(Throwable t) { if (debug) for (String str : getTrace(t)) debug(str); }
    
    public void info(String msg, Throwable t) { this.info(msg); this.info(t); }
    public void warning(String msg, Throwable t) { this.warning(msg); this.warning(t); }
    public void error(String msg, Throwable t) { this.error(msg); this.error(t); }
    public void fatal(String msg, Throwable t) { b = true; this.fatal(msg); this.fatal(t); }
    public void debug(String msg, Throwable t) { this.debug(msg); this.debug(t); }
    
    private static String[] getTrace(Throwable t) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        t.printStackTrace(pw);
        return sw.toString().split("\n");
    }
    public static Logger getLogger() { return logger; }
    
    public static Logger getLogger(String name) {
        if (name == null) return getLogger("null");
        Logger l = map.get(name);
        if (l != null) return l;
        Logger newL = new Logger(name);
        map.put(name, newL);
        return newL;
    }
    
    public static Logger getLogger(Object obj) {
        return obj == null ? getLogger("null") : getLogger(obj.getClass());
    }
    
    public static Logger getLogger(Class<?> clazz) {
        return clazz == null ? getLogger("null") : getLogger(clazz.getSimpleName());
    }
    
    @Override
    public void println(String text) {
        try { file.write(String.valueOf(text + '\n').getBytes()); }
        catch (IOException e) { throw new IllegalStateException(e); }
        out.println(text);
    }
    @Override
    public void print(String text) {
        try { file.write(String.valueOf(text).getBytes()); }
        catch (IOException e) { throw new IllegalStateException(e); }
        out.print(text);
    }
    private Logger() {
        super(out);
        this.name = "";
    }
    private Logger(String name) {
        super(out);
        this.name = "[" + name + "] ";
    }
    @Override
    public String toString() {
        return "Logger{" + name + "}";
    }
    private void print0(int color, String msg) {
        print("\r\u001B[2K");
        println(parseColors((color == 0 ? "" : "\u001B[" + color + "m") + "[" + LocalDateTime.now().format(FORMAT) + " " + switch (color) {
            case 0 -> "INFO";
            case 33 -> "WARN";
            case 91 -> "ERROR";
            case 31 -> "FATAL";
            case 92 -> "DEBUG";
            default -> "NULL";
        } + "]: " + name + msg + "\u001B[0m"));
        print("> " + Scanner.sb);
    }
    private static String parseColors(String str) {
        String finalString = str;
        Matcher hexMatcher = hexColorPattern.matcher(str);
        while (hexMatcher.find()) finalString = finalString.replace(hexMatcher.group(), "\u001B[38;2;" +
            Integer.parseInt(hexMatcher.group(1) + hexMatcher.group(2), 16) + ";" +
            Integer.parseInt(hexMatcher.group(3) + hexMatcher.group(4), 16) + ";" +
            Integer.parseInt(hexMatcher.group(5) + hexMatcher.group(6), 16) + "m");
        Matcher matcher = colorPattern.matcher(str);
        while (matcher.find()) finalString = finalString.replace('§' + matcher.group(1), ChatColor.byLegacy(matcher.group(1).charAt(0)).toAnsi());
        return finalString;
    }
    private static class Scanner {
    
        public static final StringBuilder sb = new StringBuilder();
        
        public static void write(char c) {
            if (c == '\n') {
                logger.print("\n");
                run();
                return;
            }
            if (c == '\u007F' || c == '\u0008') {
                if (sb.isEmpty()) return;
                sb.deleteCharAt(sb.length() - 1);
                logger.print("\b \b");
                return;
            }
            if (c == '\u001B' && read() == '[') {
                read();
                return;
            }
            logger.print(String.valueOf(c));
            sb.append(c);
        }
        
        private static void run() {
            String line = sb.toString().trim();
            String[] command = line.split(" ");
            sb.setLength(0);
            CommandManager.runCommand(UnderCore.getConsoleSender(), command[0], command.length < 1 ? new String[]{""} : Arrays.copyOfRange(command, 1, command.length));
        }
    }
    @Override
    public int compareTo(Logger l) {
        if (this.equals(l)) return 0;
        return this.name.compareTo(l.name);
    }
}
