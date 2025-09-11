package brcomkassin.collections.api.event;

import brcomkassin.collections.api.CollectionProgression;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class PlayerCollectionGainExperienceEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player player;
    private final CollectionProgression collectionProgression;
    private final double amount;

    public PlayerCollectionGainExperienceEvent(Player player, CollectionProgression collectionProgression, double amount) {
        this.player = player;
        this.collectionProgression = collectionProgression;
        this.amount = amount;
    }

    public Player getPlayer() {
        return player;
    }

    public CollectionProgression getPlayerCollection() {
        return collectionProgression;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}