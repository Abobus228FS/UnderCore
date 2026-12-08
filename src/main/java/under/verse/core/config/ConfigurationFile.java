package under.verse.core.config;

import java.io.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

public class ConfigurationFile {

    private final InputStream in;
    private final ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();
    
    public ConfigurationFile(InputStream file) throws IOException {
        this.in = file;
        String currentBlock = "";
        for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
            if (line.trim().length() == 0 || line.trim().charAt(0) == '#') continue;
            String[] l = line.split(":", 2);
            int i = 0;
            char[] c = l[0].toCharArray();
            for (; c.length > i && c[i] == ' '; i++) {}
            String key = calc(currentBlock, l[0].trim(), i);
            currentBlock = key;
            map.put(key, l[1].trim());
        }
        in.close();
    }
    public ConfigurationFile(File file) throws IOException {
        this(new FileInputStream(file));
    }
    public String getString(String key) {
        return map.get(key);
    }
    public int getInt(String key) {
        return Integer.parseInt(map.get(key));
    }
    public boolean getBoolean(String key) {
        return Boolean.parseBoolean(map.get(key));
    }
    private static String calc(String current, String line, int i) {
        String root = String.join(".", Arrays.copyOfRange(current.split("\\."), 0, i / 2));
        String returnn = root.isEmpty() ? line : root + "." + line;
        return returnn;
    }
}
