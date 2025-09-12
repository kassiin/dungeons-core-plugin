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
import org.joml.Vector3f;

import java.util.*;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class BurstAnimation implements CrateAnimation {

    private boolean shouldRemoveEntity;
    private boolean shouldGiveReward;
    private long removeDelay;
    private long rewardDelay;
    private int itemCount;
    private int ticksToLive;
    private double horizontalSpeed;
    private double verticalSpeed;
    private double gravity;
    private double displaySize;

    public BurstAnimation() {
        this(false, false, 0, 0,
                8,
                40,
                0.4,
                0.7,
                0.03,
                1
        );
    }

    @Override
    public void play(Entity crateEntity, Player player, CrateRewardChance rewardChance, Runnable onFinish) {
        Location center = crateEntity.getLocation();
        Random random = new Random();

        List<Spawned> active = new ArrayList<>();

        for (int i = 0; i < itemCount; i++) {
            ItemDisplay display = center.getWorld().spawn(center, ItemDisplay.class, d -> {
                d.setItemStack(new ItemStack(rewardChance.getReward().getDisplayItem()));
                Transformation t = d.getTransformation();
                t.getScale().set((float) displaySize, (float) displaySize, (float) displaySize);
                d.setTransformation(t);
            });

            Vector3f velocity = new Vector3f(
                    (float) ((random.nextDouble() - 0.5) * horizontalSpeed * 2),
                    (float) (random.nextDouble() * verticalSpeed),
                    (float) ((random.nextDouble() - 0.5) * horizontalSpeed * 2)
            );

            active.add(new Spawned(display, center.clone(), velocity, 0, ticksToLive));
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                if (active.isEmpty()) {
                    cancel();
                    if (onFinish != null) onFinish.run();
                    return;
                }

                Iterator<Spawned> it = active.iterator();
                while (it.hasNext()) {
                    Spawned s = it.next();

                    if (!s.display.isValid() || s.ticks++ >= s.maxTicks) {
                        if (s.display.isValid()) s.display.remove();
                        it.remove();
                        continue;
                    }

                    s.velocity.y -= (float) gravity;

                    s.pos.add(s.velocity.x, s.velocity.y, s.velocity.z);
                    s.display.teleport(s.pos);
                }
            }
        }.runTaskTimer(DungeonsCratesModule.getPlugin(), 0, 1);
    }

    @Override
    public CrateAnimation create(Map<String, Object> config) {
        boolean removeEntity = (boolean) config.getOrDefault("remove-entity", false);
        boolean giveReward = (boolean) config.getOrDefault("give-reward", false);
        long removeDelay = ((Number) config.getOrDefault("remove-delay", 0)).longValue();
        long rewardDelay = ((Number) config.getOrDefault("reward-delay", 0)).longValue();
        int itemCount = ((Number) config.getOrDefault("item-count", 8)).intValue();
        int ticksToLive = ((Number) config.getOrDefault("ticks-to-live", 40)).intValue();
        double horizontalSpeed = ((Number) config.getOrDefault("horizontal-speed", 0.4)).doubleValue();
        double verticalSpeed = ((Number) config.getOrDefault("vertical-speed", 0.7)).doubleValue();
        double gravity = ((Number) config.getOrDefault("gravity", 0.03)).doubleValue();
        double displaySize = ((Number) config.getOrDefault("display-size", 1)).doubleValue();

        return BurstAnimation.builder()
                .shouldRemoveEntity(removeEntity)
                .shouldGiveReward(giveReward)
                .removeDelay(removeDelay)
                .rewardDelay(rewardDelay)
                .itemCount(itemCount)
                .ticksToLive(ticksToLive)
                .horizontalSpeed(horizontalSpeed)
                .verticalSpeed(verticalSpeed)
                .gravity(gravity)
                .displaySize(displaySize)
                .build();
    }

    @Override
    public long getNextDelay() {
        return ticksToLive;
    }

    @Data
    @AllArgsConstructor
    private class Spawned {
        ItemDisplay display;
        Location pos;
        Vector3f velocity;
        int ticks;
        int maxTicks;
    }

}
