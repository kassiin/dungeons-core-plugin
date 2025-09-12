package brcomkassin.dungeonsForge.forge;

import lombok.Data;
import org.bukkit.Location;

@Data
public class Forge {

    private String name;
    private Location location;
    private Location[] points;

}
