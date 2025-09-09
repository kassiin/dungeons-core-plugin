package brcomkassin.collections.api.event;

import brcomkassin.collections.common.CollectionType;
import brcomkassin.collections.api.PlayerCollectionProgression;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class PlayerNewCollectionStageEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player player;
    private final PlayerCollectionProgression progress;
    private final CollectionType collectionType;
    private final String collectionName;
    private final int stage;

    public PlayerNewCollectionStageEvent(Player player, PlayerCollectionProgression playerCollectionProgression, CollectionType collectionType, String collectionName, int stage) {
        this.player = player;
        this.progress = playerCollectionProgression;
        this.collectionType = collectionType;
        this.collectionName = collectionName;
        this.stage = stage;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public Player getPlayer() {
        return player;
    }

    public PlayerCollectionProgression getProgress() {
        return progress;
    }

    public CollectionType getCollectionType() {
        return collectionType;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public int getStage() {
        return stage;
    }
}
