package under.verse.core.entity;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentHashMap;
import under.verse.core.network.packet.play.*;
import under.verse.core.Location;
import under.verse.core.UnderCore;
import under.verse.core.NamespaceKey;

public abstract class Entity {
    private static final AtomicInteger idCounter = new AtomicInteger();
    private Location location = new Location(UnderCore.getWorld("world"), 8, 255, 8);
    private UUID uuid;
    private final int id = idCounter.incrementAndGet();
    private final ConcurrentHashMap<NamespaceKey, Object> map = new ConcurrentHashMap<>();
    
    public int getId() { return id; }
    public UUID getUniqueId() { return uuid; }
    public void setUniqueId(UUID uuid) { this.uuid = uuid; }
    public void setData(NamespaceKey key, Object obj) { map.put(key, obj); }
    public Object getData(NamespaceKey key) { return map.get(key); }
    public void setLocation(Location location) { this.location = location; }
    public void teleport(Location location) {
        setLocation(location);
        for (Player player : UnderCore.getOnlinePlayers()) player.connection.send(new ClientboundPlayerPositionAndLookPacket(location));
    }
    public Location getLocation() {
        return location;
    }
}
