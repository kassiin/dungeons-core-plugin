package brcomkassin.dungeonsEventListening.region;

import org.bukkit.Location;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerRegionSelection {
    private final Map<UUID, Location> pos1Cache = new HashMap<>();
    private final Map<UUID, Location> pos2Cache = new HashMap<>();

    public void setPos1(UUID playerId, Location location) {
        pos1Cache.put(playerId, location);
    }

    public void setPos2(UUID playerId, Location location) {
        pos2Cache.put(playerId, location);
    }

    public Location getPos1(UUID playerId) {
        return pos1Cache.get(playerId);
    }

    public Location getPos2(UUID playerId) {
        return pos2Cache.get(playerId);
    }

    public boolean hasSelection(UUID playerId) {
        return pos1Cache.containsKey(playerId) && pos2Cache.containsKey(playerId);
    }

    public void clearSelection(UUID playerId) {
        pos1Cache.remove(playerId);
        pos2Cache.remove(playerId);
    }
}
