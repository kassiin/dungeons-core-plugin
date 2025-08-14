package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import brcomkassin.dungeonsVisualEffectsLib.modelengine.ModelEngineHandler;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.util.Vector;

import java.util.Optional;

public class FlameTigerAbility extends WeaponAbility {

    private static final String MODEL_ID = "flame_tiger_1";

    @Override
    public void execute(AbilityContext abilityContext) {
        Player player = abilityContext.player();

        VisualEffectScheduler.schedule(0)
                .then(ctx -> {
                    Optional<Entity> optionalEntity = ModelEngineHandler.playAnimation(DungeonWeaponsModule.getPlugin(),
                            player.getLocation(),
                            AnimationInfo.builder()
                                    .modelId(MODEL_ID)
                                    .animationId("animation")
                                    .scale(1.7)
                                    .removeAfterTicks(40)
                                    .build(),
                            player.getWorld().spawnEntity(player.getLocation(), EntityType.PIG)
                    );
                    if (optionalEntity.isPresent()) {
                        Entity entity = optionalEntity.get();
                        Location origin = player.getLocation();
                        Vector direction = origin.getDirection().normalize();
                        double speed = 2.0;
                        entity.setVelocity(direction.multiply(speed));

                        Bukkit.getScheduler().runTaskTimer(DungeonWeaponsModule.getPlugin(), task -> {
                            if (entity.isDead()) {
                                task.cancel();
                                return;
                            }
                            entity.getNearbyEntities(5, 4, 5).forEach(e -> {
                                if (e instanceof LivingEntity living && !living.equals(player)) {
                                    Vector knockback = direction.clone().setY(0.7);
                                    living.setVelocity(knockback);
                                    living.setFireTicks(20 * 3);
                                    living.damage(abilityContext.damage(), player);
                                }
                            });
                        }, 0L, 2L);
                    }
                })
                .run();
    }

    @Override
    public String getId() {
        return "Flame-Tiger";
    }

    @Override
    public String getDisplayName() {
        return "Flame_Tiger";
    }

}
