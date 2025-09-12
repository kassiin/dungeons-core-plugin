package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonsVisualEffectsLib.api.IModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.api.ModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.util.Vector;

import java.util.Optional;

public class FlameTigerAbility extends WeaponAbility {

    private static final String MODEL_ID = "flame_tiger_1";
    private final IModelProvider modelProvider = ModelProvider.BETTER_MODELS.getProvider();

    @Override
    public void execute(AbilityContext abilityContext) {
        Player player = abilityContext.player();

        VisualEffectScheduler.schedule(1)
                .then(ctx -> {
                    Optional<Entity> optionalEntity = modelProvider.playAnimation(DungeonWeaponsModule.getPlugin(),
                            player.getLocation(),
                            AnimationInfo.builder()
                                    .modelId(MODEL_ID)
                                    .animationId("animation")
                                    .removeAfterTicks(40)
                                    .build()
                    );
                    if (optionalEntity.isPresent()) {
                        Entity entity = optionalEntity.get();

                        Location origin = player.getLocation();
                        Vector direction = origin.getDirection().normalize();
                        double speed = 2.0;
                        entity.setVelocity(direction.multiply(speed));

                        Bukkit.getScheduler().runTaskTimer(DungeonWeaponsModule.getPlugin(), (scheduledTask) -> {
                            if (entity.isDead()) {
                                scheduledTask.cancel();
                                return;
                            }
                            entity.getNearbyEntities(5, 4, 5).forEach(e -> {
                                if (e instanceof LivingEntity living && !living.equals(player)) {
                                    Vector knockback = living.getLocation().toVector()
                                            .subtract(entity.getLocation().toVector())
                                            .normalize()
                                            .setY(0.5);
                                    living.setVelocity(knockback.multiply(1.2));
                                    living.setFireTicks(20 * 3);
                                    living.damage(abilityContext.damage(), player);
                                }
                            });
                        }, 1L, 2L);
                    }
                }).run(player.getLocation());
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
