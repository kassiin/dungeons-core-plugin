package brcomkassin.dungeonsCrates.crate.animation.types;

import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.animation.CrateAnimation;
import brcomkassin.dungeonsCrates.crate.rewards.CrateRewardChance;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class CircleParticleAnimation implements CrateAnimation {

    private final boolean shouldRemoveEntity;
    private final boolean shouldGiveReward;
    private final long removeDelay;
    private final long rewardDelay;
    private final Color color;
    private final int particleSize;
    private final double radius;
    private final int ticksToComplete;
    private final long nextDelay;

    public CircleParticleAnimation() {
        this(false, false, 0, 0, Color.RED, 1, 2, 20 * 2,0);
    }

    @Override
    public void play(Entity targetEntity, Player player, CrateRewardChance rewardChance, Runnable onFinish) {

        final Location center = targetEntity.getLocation();
        final Particle.DustOptions dustOptions = new Particle.DustOptions(color, particleSize);

        new BukkitRunnable() {
            private int currentTick = 0;

            @Override
            public void run() {
                if (currentTick >= ticksToComplete) {
                    this.cancel();

                    if (onFinish != null) {
                        onFinish.run();
                    }
                    return;
                }

                for (int i = 0; i < 360; i += 10) {
                    double toRadians = Math.toRadians(i);
                    double x = radius * Math.cos(toRadians);
                    double z = radius * Math.sin(toRadians);

                    Location particleLoc = center.clone().add(x, 0.2, z);
                    center.getWorld().spawnParticle(Particle.DUST, particleLoc, 0, dustOptions);
                }
                currentTick++;
            }
        }.runTaskTimer(DungeonsCratesModule.getPlugin(), 0, 1);
    }

    @Override
    public CrateAnimation create(Map<String, Object> config) {

        boolean removeEntity = (boolean) config.getOrDefault("remove-entity", false);
        boolean giveReward = (boolean) config.getOrDefault("give-reward", false);
        long removeDelay = ((Number) config.getOrDefault("remove-delay", 0)).longValue();
        long rewardDelay = ((Number) config.getOrDefault("reward-delay", 0)).longValue();
        double radius = ((Number) config.getOrDefault("radius", 2)).doubleValue();
        int ticksToComplete = ((Number) config.getOrDefault("ticks-to-complete", 20 * 2)).intValue();
        long nextDelay = ((Number) config.getOrDefault("next-delay", 0)).longValue();

        Map<String, Object> colorConfig = (Map<String, Object>) config.getOrDefault("particle", Map.of());

        int r = ((Number) colorConfig.getOrDefault("r", 255)).intValue();
        int g = ((Number) colorConfig.getOrDefault("g", 255)).intValue();
        int b = ((Number) colorConfig.getOrDefault("b", 255)).intValue();
        int size = ((Number) colorConfig.getOrDefault("size", 1)).intValue();

        Color particleColor = Color.fromRGB(r, g, b);

        return CircleParticleAnimation.builder()
                .shouldRemoveEntity(removeEntity)
                .shouldGiveReward(giveReward)
                .removeDelay(removeDelay)
                .rewardDelay(rewardDelay)
                .color(particleColor)
                .particleSize(size)
                .radius(radius)
                .ticksToComplete(ticksToComplete)
                .nextDelay(nextDelay)
                .build();
    }

}
