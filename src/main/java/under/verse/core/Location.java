package under.verse.core;

import under.verse.core.block.Block;

public class Location implements Cloneable, Comparable<Location> {//БОЙЛЕРПЛЕЙТ ВЕЗДЕ ОТ НЕГО НЕ УБЕЖАТЬ НАДО ЕГО ДЕЛАТЬ АХАХХАХАХА

    private double x, y, z;
    private float yaw, pitch;
    private static final World world = World.w;//kostily
    
    public Location(World w, double x, double y, double z) {
        this(w, x, y, z, 0f, 0f);
    }
    public Location(World w, double x, double y, double z, float yaw, float pitch) {//ИГНОРИМ w ПОКАЧТО
        this.setX(x);
        this.setY(y);
        this.setZ(z);
        this.setYaw(yaw);
        this.setPitch(pitch);
    }
    public Location set(double x, double y, double z) {
        return this.set(x, y, z, getYaw(), getPitch());
    }
    public Location set(float yaw, float pitch) {
        return this.set(getX(), getY(), getZ(), yaw, pitch);
    }
    public Location set(double x, double y, double z, float yaw, float pitch) {
        this.setX(x);
        this.setY(y);
        this.setZ(z);
        this.setYaw(yaw);
        this.setPitch(pitch);
        return this;
    }
    public Location add(double x, double y, double z) {
        return this.add(x, y, z, 0f, 0f);
    }
    public Location add(float yaw, float pitch) {
        return this.add(0, 0, 0, yaw, pitch);
    }
    public Location add(double x, double y, double z, float yaw, float pitch) {
        this.addX(x);
        this.addY(y);
        this.addZ(z);
        this.addYaw(yaw);
        this.addPitch(pitch);
        return this;
    }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }
    public Block getBlock() { return world.getBlockAt((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)); }
    public World getWorld() { return world; }
    public Location setX(double x) { if (!Double.isFinite(x)) throw new IllegalArgumentException("x не может быть " + x); this.x = x; return this; }
    public Location setY(double y) { if (!Double.isFinite(y)) throw new IllegalArgumentException("y не может быть " + y); this.y = y; return this; }
    public Location setZ(double z) { if (!Double.isFinite(z)) throw new IllegalArgumentException("z не может быть " + z); this.z = z; return this; }
    public Location setYaw(float yaw) { if (!Float.isFinite(yaw)) throw new IllegalArgumentException("yaw не может быть " + yaw); this.yaw = yaw; return this; }
    public Location setPitch(float pitch) { if (!Float.isFinite(pitch)) throw new IllegalArgumentException("pitch не может быть " + pitch); this.pitch = pitch; return this; }
    public Location addX(double x) { return setX(getX() + x); }
    public Location addY(double y) { return setY(getY() + y); }
    public Location addZ(double z) { return setZ(getZ() + z); }
    public Location addYaw(float yaw) { return setYaw(getYaw() + yaw); }
    public Location addPitch(float pitch) { return setPitch(getPitch() + pitch); }
    //public World setWorld(World w) { this.world = w; }
    
    @Override
    public String toString() {
        return "Location{x=" + x + ",y=" + y + ",z=" + z + "}";
    }
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (!(obj instanceof Location l)) return false;
        if (l.x != this.x) return false;
        if (l.y != this.y) return false;
        if (l.z != this.z) return false;
        if (l.yaw != this.yaw) return false;
        if (l.pitch != this.pitch) return false;
        if (l.world != this.world) return false;
        return true;
    }
    @Override
    public int hashCode() {
        return ((((Double.hashCode(x) * 31 + Double.hashCode(y)) * 31 + Double.hashCode(z)) * 31 + Float.hashCode(yaw)) * 31 + Float.hashCode(pitch)) * 31 + world.hashCode();
    }
    public double lengthSquared() { return x * x + y * y + z * z; }
    public double length() { return Math.sqrt(this.lengthSquared()); }
    public double distanceSquared(Location loc) {
        if (loc == null) throw new IllegalArgumentException("location не может быть null");
        double dx = this.x - loc.x;
        double dy = this.y - loc.y;
        double dz = this.z - loc.z;
        return dx * dx + dy * dy + dz * dz;
    }
    public double distance(Location loc) { return Math.sqrt(this.distanceSquared(loc)); }
    
    @Override
    public int compareTo(Location loc) {
        if (this.equals(loc)) return 0;
        double length = this.lengthSquared();
        double lengthAnother = loc.lengthSquared();
        return length > lengthAnother ? 1 : (length == lengthAnother ? 0 : -1);
    }
    @Override
    public Location clone() {
        try {
            return (Location) super.clone();
        } catch (Throwable t) {
            Logger.getLogger("Location").fatal("Произошла фатальная ошибка в копировании under.verse.core.Location", t);
            return null;
        }
    }
}
