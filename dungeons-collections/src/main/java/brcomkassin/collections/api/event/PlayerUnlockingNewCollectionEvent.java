package brcomkassin.collections.api.event;

import brcomkassin.collections.configuration.model.CollectionConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class PlayerUnlockingNewCollectionEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player player;
    private final CollectionConfiguration collectionConfiguration;

    public PlayerUnlockingNewCollectionEvent(Player player, CollectionConfiguration collectionConfiguration) {
        this.player = player;
        this.collectionConfiguration = collectionConfiguration;
    }

    public Player getPlayer() {
        return player;
    }

    public CollectionConfiguration getCollectionConfiguration() {
        return collectionConfiguration;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}