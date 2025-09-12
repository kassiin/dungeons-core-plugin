package brcomkassin.dungeonsCrates.crate.animation.types;

import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.animation.CrateAnimation;
import brcomkassin.dungeonsCrates.crate.rewards.CrateRewardChance;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;

import java.util.Map;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)

public class AscendSpinAnimation implements CrateAnimation {

    private boolean shouldRemoveEntity;
    private boolean shouldGiveReward;
    private long removeDelay;
    private long rewardDelay;
    private int ticksToComplete;
    private double ascendSpeed;
    private long rotationSpeed;
    private double displaySize;
    private long nextDelay;

    public AscendSpinAnimation() {
        this(false, false, 0, 0, 40, 0.05, 10, 1, 0);
    }

    @Override
    public void play(Entity crateEntity, Player player, CrateRewardChance rewardChance, Runnable onFinish) {
        Location start = crateEntity.getLocation();

        ItemDisplay display = start.getWorld().spawn(start, ItemDisplay.class, d -> {
            d.setItemStack(new ItemStack(rewardChance.getReward().getDisplayItem()));
            d.setTransformation(d.getTransformation());
        });

        Transformation transformation = display.getTransformation();

        transformation.getScale().set(displaySize, displaySize, displaySize);

        new BukkitRunnable() {
            private int tick = 0;
            private double yOffset = 0;

            @Override
            public void run() {
                if (tick >= ticksToComplete || !display.isValid()) {
                    display.remove();
                    if (onFinish != null) onFinish.run();
                    cancel();
                    return;
                }

                double radians = Math.toRadians(rotationSpeed);
                yOffset += ascendSpeed;

                transformation.getRightRotation().rotateY((float) radians);
                display.teleport(start.clone().add(0, yOffset, 0));
                display.setTransformation(transformation);
                tick++;
            }
        }.runTaskTimer(DungeonsCratesModule.getPlugin(), 0, 1);
    }

    @Override
    public long getNextDelay() {
        return nextDelay;
    }

    @Override
    public CrateAnimation create(Map<String, Object> config) {
        boolean removeEntity = (boolean) config.getOrDefault("remove-entity", false);
        boolean giveReward = (boolean) config.getOrDefault("give-reward", false);
        long removeDelay = ((Number) config.getOrDefault("remove-delay", 0)).longValue();
        long rewardDelay = ((Number) config.getOrDefault("reward-delay", 0)).longValue();
        int ticksToComplete = ((Number) config.getOrDefault("ticks-to-complete", 40)).intValue();
        double ascendSpeed = ((Number) config.getOrDefault("ascend-speed", 0.05)).doubleValue();
        long rotationSpeed = ((Number) config.getOrDefault("rotation-speed", 10)).longValue();
        double displaySize = ((Number) config.getOrDefault("display-size", 1)).doubleValue();
        long nextDelay = ((Number) config.getOrDefault("next-delay", 0)).longValue();

        return AscendSpinAnimation.builder()
                .shouldRemoveEntity(removeEntity)
                .shouldGiveReward(giveReward)
                .removeDelay(removeDelay)
                .rewardDelay(rewardDelay)
                .ticksToComplete(ticksToComplete)
                .ascendSpeed(ascendSpeed)
                .rotationSpeed(rotationSpeed)
                .displaySize(displaySize)
                .nextDelay(nextDelay)
                .build();
    }
}
