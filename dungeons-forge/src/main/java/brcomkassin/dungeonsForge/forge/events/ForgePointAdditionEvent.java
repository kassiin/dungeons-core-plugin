package brcomkassin.dungeonsForge.forge.events;

import brcomkassin.dungeonsForge.forge.Forge;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class ForgePointAdditionEvent extends ForgeEvent {

    private final Player player;
    private final Forge forge;
    private final Location pointLocation;

    public ForgePointAdditionEvent(Player player, Forge forge, Location pointLocation) {
        this.player = player;
        this.forge = forge;
        this.pointLocation = pointLocation;
    }

    public Player getPlayer() {
        return player;
    }

    public Forge getForge() {
        return forge;
    }

    public Location getPointLocation() {
        return pointLocation;
    }
}
