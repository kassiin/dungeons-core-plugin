package brcomkassin.dungeonsForge.forge;

import brcomkassin.commons.utils.KColoredLogger;
import lombok.Data;
import org.bukkit.Location;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

@Data
public class Forge {
    private final String name;
    private final Location location;
    private final Map<Integer, Location> points = new HashMap<>();

    public Forge(String name, Location location) {
        this.name = name;
        this.location = location;
    }

    public void setPoint(int index, Location loc) {
        points.put(index, loc);
    }

    public void removePoint(int index) {
        points.remove(index);
    }

    public void removePoint(Location location) {
        points.values().removeIf(loc -> loc.equals(location));
    }

    public Optional<Location> getPoint(int index) {
        return Optional.ofNullable(points.get(index));
    }

    public Optional<Location> getPoint(Location pointLocation) {
        for (Map.Entry<Integer, Location> info : points.entrySet()) {
            Location location = info.getValue();
            if (compareLocations(location, pointLocation)) return Optional.of(pointLocation);
        }
        return Optional.empty();
    }

    private boolean compareLocations(Location loc1, Location loc2) {
        return loc1.getX() == loc2.getX() && loc1.getY() == loc2.getY() && loc1.getZ() == loc2.getZ();
    }

}
