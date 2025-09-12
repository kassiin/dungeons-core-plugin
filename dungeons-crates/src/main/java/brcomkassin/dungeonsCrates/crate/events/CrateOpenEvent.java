package brcomkassin.dungeonsCrates.crate.events;

import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.rewards.CrateRewardChance;
import lombok.Getter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

@Getter
public class CrateOpenEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private final Player player;
    private final Crate crate;
    private final Entity baseEntity;
    private final CrateRewardChance rewardChance;

    private boolean cancelled;

    public CrateOpenEvent(Player player, Crate crate, Entity baseEntity, CrateRewardChance rewardChance) {
        this.player = player;
        this.crate = crate;
        this.baseEntity = baseEntity;
        this.rewardChance = rewardChance;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}