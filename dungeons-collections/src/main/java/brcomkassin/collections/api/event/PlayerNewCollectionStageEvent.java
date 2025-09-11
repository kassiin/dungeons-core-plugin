package brcomkassin.collections.api.event;

import brcomkassin.collections.api.CollectionProgression;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class PlayerNewCollectionStageEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player player;
    private final CollectionProgression collection;

    public PlayerNewCollectionStageEvent(Player player, CollectionProgression collection) {
        this.player = player;
        this.collection = collection;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public Player getPlayer() {
        return player;
    }

    public CollectionProgression getCollection() {
        return collection;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
