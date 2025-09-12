package brcomkassin.dungeonsEventListening.region;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.util.Vector;

import java.io.Serializable;

@Getter
public final class Region implements Serializable {
    private final String id;
    private final String worldName;
    private final Vector minPoint;
    private final Vector maxPoint;

    public Region(String id, Location pos1, Location pos2) {
        if (!pos1.getWorld().equals(pos2.getWorld())) {
            throw new IllegalArgumentException("As localizações devem estar no mesmo mundo.");
        }
        this.id = id;
        this.worldName = pos1.getWorld().getName();
        this.minPoint = Vector.getMinimum(pos1.toVector(), pos2.toVector());
        this.maxPoint = Vector.getMaximum(pos1.toVector(), pos2.toVector());
    }

    public boolean contains(Location loc) {
        if (!loc.getWorld().getName().equals(this.worldName)) {
            return false;
        }
        Vector v = loc.toVector();
        return v.getX() >= minPoint.getX() && v.getX() <= maxPoint.getX() &&
                v.getY() >= minPoint.getY() && v.getY() <= maxPoint.getY() &&
                v.getZ() >= minPoint.getZ() && v.getZ() <= maxPoint.getZ();
    }
}