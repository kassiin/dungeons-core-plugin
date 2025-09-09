package brcomkassin.collections.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class PlayerCollectionGainExperienceEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    public PlayerCollectionGainExperienceEvent() {
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }
}
