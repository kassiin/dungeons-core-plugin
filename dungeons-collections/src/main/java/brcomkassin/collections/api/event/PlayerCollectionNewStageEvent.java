package brcomkassin.collections.api.event;

import brcomkassin.collections.api.PlayerCollection;
import brcomkassin.collections.dao.enums.CollectionType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class PlayerCollectionNewStageEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player player;
    private final PlayerCollection collection;
    private final CollectionType type;
    private final int stage;

    public PlayerCollectionNewStageEvent(Player player, PlayerCollection collection, CollectionType type, int stage) {
        this.player = player;
        this.collection = collection;
        this.type = type;
        this.stage = stage;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public Player getPlayer() {
        return player;
    }

    public PlayerCollection getCollection() {
        return collection;
    }

    public CollectionType getType() {
        return type;
    }

    public int getStage() {
        return stage;
    }
}
