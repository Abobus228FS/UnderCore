package under.verse.core.network;

import under.verse.core.network.packet.Packet;
import under.verse.core.Logger;
import under.verse.core.util.Varint;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import under.verse.core.Location;

public class DataInStream extends InputStream {

    private final InputStream in;
    private final NetworkManager manager;
    private static final HashMap<Class<?>, Reader> map = new HashMap<>();
    
    static {
    
        Reader intSup = (in) -> {
            byte[] v = in.readNBytes(4);
            return ((int) (v[0] & 0xFF) << 24) |
                 ((int) (v[1] & 0xFF) << 16) |
                 ((int) (v[2] & 0xFF) << 8)  |
                 ((int) (v[3] & 0xFF));
        };
        
        Reader longSup = (in) -> {
            byte[] v = in.readNBytes(8);
            return ((long) (v[0] & 0xFF) << 56) |
                 ((long) (v[1] & 0xFF) << 48) |
                 ((long) (v[2] & 0xFF) << 40) |
                 ((long) (v[3] & 0xFF) << 32) |
                 ((long) (v[4] & 0xFF) << 24) |
                 ((long) (v[5] & 0xFF) << 16) |
                 ((long) (v[6] & 0xFF) << 8)  |
                 ((long) (v[7] & 0xFF));
        };
        
        Reader shortSup = (in) -> {
            byte[] v = in.readNBytes(2);
            return (short) (((v[0] & 0xFF) << 8) | (v[1] & 0xFF));
        };
        
        Reader charSup = (in) -> (char) in.read(short.class).shortValue();
        Reader floatSup = (in) -> Float.intBitsToFloat(in.read(int.class));
        Reader doubleSup = (in) -> Double.longBitsToDouble(in.read(long.class));
        Reader byteSup = (in) -> (byte) in.read();
        Reader boolSup = (in) -> in.read() != 0;
        
        map.put(int.class, intSup);
        map.put(Integer.class, intSup);
        map.put(long.class, longSup);
        map.put(Long.class, longSup);
        map.put(short.class, shortSup);
        map.put(Short.class, shortSup);
        map.put(char.class, charSup);
        map.put(Character.class, charSup);
        map.put(float.class, floatSup);
        map.put(Float.class, floatSup);
        map.put(double.class, doubleSup);
        map.put(Double.class, doubleSup);
        map.put(byte.class, byteSup);
        map.put(Byte.class, byteSup);
        map.put(boolean.class, boolSup);
        map.put(Boolean.class, boolSup);
        map.put(String.class, (in) -> new String(in.readNBytes(in.read(Varint.class).intValue()), StandardCharsets.UTF_8));
        map.put(Varint.class, (in) -> new Varint(in.readVarint()));
        map.put(Location.class, (in) -> {
            long val = in.read(long.class);
            int x = (int) (val >> 38);
            int y = (int) (val >> 26) & 255;
            int z = (int) ((val << 38) >> 38);
            return new Location(in.getManager().getPlayer().getLocation().getWorld(), x, y, z);
        });
    }
    
    public DataInStream(InputStream in, NetworkManager manager) {
        this.in = in;
        this.manager = manager;
    }
    public NetworkManager getManager() { return manager; }
    @Deprecated
    public int readVarint() throws IOException {
            int varInt = 0;
            int length = 0;
            do {
                int varIntByte = in.read();
                length++;
                if (varIntByte == -1) return -1;
                if (length > 5) {
                    throw new IOException("VarInt слишком большой");
                }
                if (varIntByte >= 128) {
                    varIntByte = varIntByte - 128;
                    varInt |= (varIntByte << (7 * (length - 1)));
                } else {
                    varInt |= (varIntByte << (7 * (length - 1)));
                    return varInt;
                }
            } while (true);
    }
    public String readString() throws IOException {
        return new String(in.readNBytes(readVarint()), StandardCharsets.UTF_8);
    }
    public int read() throws IOException {
        return in.read();
    }
    public byte[] readNBytes(int v) throws IOException {
        return in.readNBytes(v);
    }
    public void skipNBytes(int v) throws IOException {
        in.skipNBytes(v);
    }
    public void skip(int v) throws IOException {
        in.skipNBytes(v);
    }
    public <T> T read(Class<T> type) throws IOException {
        Reader r = map.get(type);
        if (r != null) return (T) r.read(this);
        throw new IllegalArgumentException(type.getName() + " не является допустимым типом для чтения");
    }
}
