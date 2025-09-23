package brcomkassin.dungeonsForge.forge;

import brcomkassin.commons.utils.KColoredLogger;
import lombok.Data;
import org.bukkit.Location;

import java.util.*;

@Data
public class Forge {
    private final String name;
    private final Location location;
    private final Map<Integer, Location> points = new HashMap<>();

    public Forge(String name, Location location) {
        this.name = name;
        this.location = location;
        points.put(1, null);
        points.put(2, null);
        points.put(3, null);
        points.put(4, null);
    }

    public void setPoint(int index, Location loc) {
        points.put(index, loc);
    }

    public boolean addPoint(Location location) {
        for (int i = 1; i <= points.size(); i++) {
            if (points.get(i) == null) {
                points.put(i, location);
                return true;
            }
        }
        return false;
    }

    public boolean removePoint(Location location) {
        for (int i = 1; i <= points.size(); i++) {
            Location current = points.get(i);
            if (current != null && compareLocations(current, location)) {
                points.put(i, null);
                return true;
            }
        }
        return false;
    }

    public Optional<Location> getPoint(int index) {
        return Optional.ofNullable(points.get(index));
    }

    public Optional<Location> getPoint(Location pointLocation) {
        for (Map.Entry<Integer, Location> info : points.entrySet()) {
            Location location = info.getValue();
            if (location == null) continue;
            if (compareLocations(location, pointLocation)) return Optional.of(pointLocation);
        }
        return Optional.empty();
    }

    private boolean compareLocations(Location loc1, Location loc2) {
        return loc1.getX() == loc2.getX() && loc1.getY() == loc2.getY() && loc1.getZ() == loc2.getZ();
    }

    public List<Location> getOccupiedPoints() {
        List<Location> occupiedPoints = new ArrayList<>();
        for (int i = 1; i <= points.size(); i++) {
            Location loc = points.get(i);
            if (loc != null) {
                KColoredLogger.info("POSIÇAO: " + i + " PREENCHIDA");
                occupiedPoints.add(loc);
            }
        }

        return occupiedPoints;
    }

    public boolean containsSpaceForPoint() {
        for (int i = 1; i <= points.size(); i++) {
            KColoredLogger.info("Percorrendo posiçao: " + i);
            Location loc = points.get(i);
            if (loc == null) {
                KColoredLogger.info("POSIÇAO: " + i + " ESTA VAZIA");
                return true;
            }
        }
        return false;
    }

}
