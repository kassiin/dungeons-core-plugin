package brcomkassin.dungeonWeapons.ability;

import brcomkassin.commons.utils.KTrigUtils;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonsVisualEffectsLib.api.IModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.api.ModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public class DemonicCircle extends WeaponAbility {

    private final IModelProvider modelProvider = ModelProvider.BETTER_MODELS.getProvider();

    @Override
    public void execute(AbilityContext abilityContext) {
        Player player = abilityContext.player();

        Location center = player.getLocation().add(0, 1, 0);

        double damage = abilityContext.damage();

        VisualEffectScheduler.schedule(1)
                .then(ctx -> {
                    modelProvider.playAnimation(DungeonWeaponsModule.getPlugin(),
                            player.getLocation(),
                            AnimationInfo.builder()
                                    .modelId("mf_class_witch_sneak_rightclick_st_vfx_inncircle")
                                    .animationId("spawn")
                                    .looping(false)
                                    .removeAfterTicks(155)
                                    .scale(0.8)
                                    .build());
                    modelProvider.playAnimation(DungeonWeaponsModule.getPlugin(),
                            player.getLocation(),
                            AnimationInfo.builder()
                                    .modelId("mf_class_witch_holdshift_vfx")
                                    .animationId("idle")
                                    .looping(false)
                                    .removeAfterTicks(155)
                                    .scale(1.2)
                                    .build());

                    new BukkitRunnable() {
                        int timer = 0;
                        List<Location> circleLocations;

                        @Override
                        public void run() {
                            if (timer == 0) {
                                circleLocations = KTrigUtils.generateCircle(center, 10, 60);
                            }

                            if (timer <= 4) {
                                timer++;
                                return;
                            }

                            if (timer >= 15) {
                                timer = 0;
                                cancel();
                                return;
                            }

                            Particle.DustOptions dustOptionsPurple =
                                    new Particle.DustOptions(Color.fromRGB(96, 33, 153), 20);

                            for (Location loc : circleLocations) {
                                loc.getWorld().spawnParticle(Particle.DUST, loc, 0, dustOptionsPurple);
                            }

                            int particlesPerTick = 15;
                            double radius = 10;
                            double height = 6;

                            Particle.DustOptions dustOptionsRed =
                                    new Particle.DustOptions(Color.fromRGB(201, 0, 0), 25);

                            for (int i = 0; i < particlesPerTick; i++) {
                                double angle = Math.random() * 2 * Math.PI;
                                double r = Math.sqrt(Math.random()) * radius;
                                double x = center.getX() + r * Math.cos(angle);
                                double z = center.getZ() + r * Math.sin(angle);
                                double y = center.getY() + (height -= 0.6);

                                Location spawnLoc = new Location(center.getWorld(), x, y, z);
                                Vector velocity = new Vector(0, -0.25, 0);

                                center.getWorld().spawnParticle(Particle.DUST, spawnLoc, 0,
                                        velocity.getX(), velocity.getY(), velocity.getZ(), 1, dustOptionsRed);
                            }

                            KTrigUtils.getEntitiesInCylinder(player, center, 10, 4).stream()
                                    .filter(entity -> !(entity instanceof Display))
                                    .filter(entity -> entity instanceof LivingEntity)
                                    .map(entity -> (LivingEntity) entity)
                                    .forEach(entity -> entity.damage(damage, player));

                            timer++;
                        }
                    }.runTaskTimer(DungeonWeaponsModule.getPlugin(), 0, 10);
                }).run(player.getLocation());
    }

    @Override
    public String getId() {
        return "Demonic-Circle";
    }

    @Override
    public String getDisplayName() {
        return "Demonic_Circle";
    }

    @Override
    public long cooldown() {
        return 7;
    }

    @Override
    public double damage() {
        return 10;
    }
}
