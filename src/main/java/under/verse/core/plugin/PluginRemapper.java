package under.verse.core.plugin;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class PluginRemapper {

    private static final PluginRemapper instance = new PluginRemapper();

    private PluginRemapper() {}

    public static PluginRemapper get() {
        return instance;
    }

    public File remap(File inFile) throws IOException {
        File outFile = new File("plugins/remapped/" + inFile.getName());
        if (outFile.exists()) return outFile;
        outFile.getParentFile().mkdirs();

        try (ZipInputStream in = new ZipInputStream(new FileInputStream(inFile));
             ZipOutputStream out = new ZipOutputStream(new FileOutputStream(outFile))) {

            ZipEntry entry;
            while ((entry = in.getNextEntry()) != null) {
                byte[] bytes = in.readAllBytes();
                out.putNextEntry(new ZipEntry(entry.getName()));

                if (!entry.isDirectory() && isClassFile(bytes)) {
                    out.write(remapClass(bytes));
                } else {
                    out.write(bytes);
                }

                out.closeEntry();
                in.closeEntry();
            }
        }
        return outFile;
    }

    private boolean isClassFile(byte[] bytes) {
        return bytes.length >= 24
                && bytes[0] == (byte) 0xCA
                && bytes[1] == (byte) 0xFE
                && bytes[2] == (byte) 0xBA
                && bytes[3] == (byte) 0xBE;
    }

    private byte[] remapClass(byte[] bytes) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(bytes.length + 64);

        // Копируем заголовок (magic + minor + major + constant_pool_count)
        out.write(bytes, 0, 10);

        int cpCount = ((bytes[8] & 0xFF) << 8) | (bytes[9] & 0xFF);
        int pos = 10;

        for (int i = 1; i < cpCount; i++) {
            int tag = bytes[pos] & 0xFF;

            if (tag == 1) { // UTF_8
                int len = ((bytes[pos + 1] & 0xFF) << 8) | (bytes[pos + 2] & 0xFF);
                String str = new String(bytes, pos + 3, len, StandardCharsets.UTF_8);

                if (str.contains("org/bukkit/")) {
                    str = str.replace("org/bukkit/", "under/verse/core/");
                    byte[] newBytes = str.getBytes(StandardCharsets.UTF_8);
                    out.write(1);
                    out.write((newBytes.length >> 8) & 0xFF);
                    out.write(newBytes.length & 0xFF);
                    out.write(newBytes, 0, newBytes.length);
                } else {
                    out.write(bytes, pos, 3 + len);
                }
                pos += 3 + len;
            } else {
                int len = PoolConstant.getLength(tag);
                out.write(bytes, pos, len);
                pos += len;

                // LONG (5) и DOUBLE (6) занимают два слота в Constant Pool
                if (tag == 5 || tag == 6) {
                    i++;
                }
            }
        }

        // Дописываем остаток файла (поля, методы, байткод, атрибуты)
        out.write(bytes, pos, bytes.length - pos);
        return out.toByteArray();
    }
}

