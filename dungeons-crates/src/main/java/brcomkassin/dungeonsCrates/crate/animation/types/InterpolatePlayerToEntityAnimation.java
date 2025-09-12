package brcomkassin.dungeonsCrates.crate.animation.types;

import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.animation.CrateAnimation;
import brcomkassin.dungeonsCrates.crate.animation.CrateAnimationManager;
import brcomkassin.dungeonsCrates.crate.rewards.CrateRewardChance;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class InterpolatePlayerToEntityAnimation implements CrateAnimation {

    private boolean shouldRemoveEntity;
    private boolean shouldGiveReward;
    private long removeDelay;
    private long rewardDelay;
    private long nextDelay;

    public InterpolatePlayerToEntityAnimation() {
        this(false, false, 0, 0, 0);
    }

    @Override
    public void play(Entity targetEntity, Player player, CrateRewardChance rewardChance, Runnable onFinish) {
        player.setGameMode(GameMode.SPECTATOR);
        CrateAnimationManager.start(player);
        final Location endLocation = getEndLocation(targetEntity);
        final AtomicBoolean isTeleporting = new AtomicBoolean(false);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (isTeleporting.get()) return;

                if (player == null || !player.isOnline()) {
                    this.cancel();
                    return;
                }

                Location currentLocation = player.getLocation();
                double remainingDistance = currentLocation.distance(endLocation);

                if (remainingDistance <= 0.1) {
                    Vector finalLookDirection = targetEntity.getLocation().toVector().subtract(endLocation.toVector());
                    endLocation.setDirection(finalLookDirection);
                    endLocation.add(0, 0.5, 0);

                    player.teleportAsync(endLocation);
                    player.setGameMode(GameMode.SURVIVAL);
                    CrateAnimationManager.stop(player);

                    this.cancel();
                    if (onFinish != null) {
                        onFinish.run();
                    }
                    return;
                }

                Vector direction = endLocation.toVector().subtract(currentLocation.toVector()).normalize();
                double speed = remainingDistance * 0.1;
                Vector step = direction.multiply(speed);
                Location newLocation = currentLocation.clone().add(step);

                Vector lookDirection = targetEntity.getLocation().toVector().subtract(newLocation.toVector());

                newLocation.setDirection(lookDirection);

                isTeleporting.set(true);
                player.teleportAsync(newLocation).thenRun(() -> isTeleporting.set(false));
            }
        }.runTaskTimer(DungeonsCratesModule.getPlugin(), 0, 1);
    }

    private Location getEndLocation(Entity targetEntity) {
        Vector directionVector = targetEntity.getLocation().getDirection();
        Vector offset = directionVector.multiply(2.5);
        return targetEntity.getLocation().clone().add(offset);
    }

    @Override
    public CrateAnimation create(Map<String, Object> config) {
        boolean removeEntity = (boolean) config.getOrDefault("remove-entity", false);
        boolean giveReward = (boolean) config.getOrDefault("give-reward", false);
        long removeDelay = ((Number) config.getOrDefault("remove-delay", 0)).longValue();
        long rewardDelay = ((Number) config.getOrDefault("reward-delay", 0)).longValue();
        long nextDelay = ((Number) config.getOrDefault("next-delay", 0)).longValue();

        return InterpolatePlayerToEntityAnimation.builder()
                .shouldRemoveEntity(removeEntity)
                .shouldGiveReward(giveReward)
                .removeDelay(removeDelay)
                .rewardDelay(rewardDelay)
                .nextDelay(nextDelay)
                .build();
    }

    @Override
    public long getNextDelay() {
        return nextDelay;
    }

}
