package brcomkassin.dungeonsEventListening.region.events;

import brcomkassin.dungeonsEventListening.region.Region;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class RegionEnterEvent extends PlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Region region;

    public RegionEnterEvent(Player who, Region region) {
        super(who);
        this.region = region;
    }

    public Region getRegion() {
        return region;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
