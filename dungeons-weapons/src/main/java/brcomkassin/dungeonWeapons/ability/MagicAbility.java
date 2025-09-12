package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonsVisualEffectsLib.api.IModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.api.ModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Collection;

public class MagicAbility extends WeaponAbility {

    private final IModelProvider modelProvider = ModelProvider.BETTER_MODELS.getProvider();

    @Override
    public void execute(AbilityContext abilityContext) {
        Player player = abilityContext.player();
        double damage = abilityContext.damage();

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()) {
                    cancel();
                    return;
                }
                if (ticks == 0) {
                    spawnAndTrackProjectile(player, "mf_class_witch_normalattack_left", -0.8, 0.3, 1.0, damage);
                }
                if (ticks == 7) {
                    spawnAndTrackProjectile(player, "mf_class_witch_normalattack_right", 0.8, 0.3, 1.0, damage);
                }
                if (ticks == 15) {
                    spawnAndTrackProjectile(player, "mf_class_witch_normalattack_down", 0.0, -0.2, 1.0, damage);
                }

                ticks++;

                if (ticks > 15) {
                    cancel();
                }
            }
        }.runTaskTimer(DungeonWeaponsModule.getPlugin(), 0L, 1L);
    }

    private void spawnAndTrackProjectile(Player player, String model, double rightOffset, double upOffset, double forwardOffset, double damage) {
        Location playerEyeLoc = player.getEyeLocation();
        Vector direction = playerEyeLoc.getDirection().normalize();

        Vector right = direction.clone().crossProduct(new Vector(0, 1, 0)).normalize();
        Vector up = right.clone().crossProduct(direction).normalize();

        Location spawnPoint = playerEyeLoc.clone()
                .add(right.multiply(rightOffset))
                .add(up.multiply(upOffset))
                .add(direction.clone().multiply(forwardOffset));

        Vector velocity = direction.multiply(1.2);

        Entity projectile = spawnProjectileEntity(spawnPoint, model);

        new BukkitRunnable() {
            int lifeTicks = 0;

            @Override
            public void run() {
                if (projectile == null || !projectile.isValid() || projectile.isDead() || lifeTicks++ >= 20 * 5) {
                    if (projectile != null && projectile.isValid()) {
                        projectile.remove();
                    }
                    cancel();
                    return;
                }

                projectile.teleport(projectile.getLocation().add(velocity));

                if (projectile.getLocation().getBlock().getType().isSolid()) {
                    projectile.remove();
                    playImpactAnimation(player, projectile.getLocation());
                    cancel();
                    return;
                }

                Collection<Entity> nearbyEntities = projectile.getNearbyEntities(1, 1, 1);
                for (Entity entity : nearbyEntities) {
                    if (entity instanceof LivingEntity livingEntity && !livingEntity.equals(player) && !livingEntity.isDead()) {
                        if (livingEntity.getBoundingBox().expand(0.1).overlaps(projectile.getBoundingBox())) {
                            livingEntity.damage(damage, entity);
                            projectile.remove();
                            cancel();
                            return;
                        }
                    }
                }
            }
        }.runTaskTimer(DungeonWeaponsModule.getPlugin(), 0L, 1L);
    }

    private void playImpactAnimation(Player owner, Location impactLocation) {
        Location orientedImpactLocation = impactLocation.clone();
        orientedImpactLocation.setDirection(owner.getEyeLocation().getDirection());

        VisualEffectScheduler.schedule(0)
                .then(ctx -> {
                    modelProvider.playAnimation(DungeonWeaponsModule.getPlugin(),
                            orientedImpactLocation,
                            AnimationInfo.builder()
                                    .modelId("mf_class_witch_normalattack_end")
                                    .animationId("spawn")
                                    .removeAfterTicks(40)
                                    .scale(1.5)
                                    .build());
                })
                .run(impactLocation);
    }

    private ItemDisplay spawnProjectileEntity(Location loc, String model) {
        ItemDisplay stand = (ItemDisplay) modelProvider.defaultBaseEntity(loc);
        modelProvider.loadModel(stand, model, 1.5);
        return stand;
    }

    @Override
    public String getId() {
        return "Magic";
    }

    @Override
    public String getDisplayName() {
        return "Magic";
    }

    @Override
    public double damage() {
        return 10;
    }
}
