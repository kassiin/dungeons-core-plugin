package brcomkassin.dungeonWeapons.ability;

import brcomkassin.commons.utils.KTrigUtils;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonsVisualEffectsLib.api.IModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.api.ModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;

public class DemonicCircle extends WeaponAbility {

        private final IModelProvider modelProvider = ModelProvider.BETTER_MODELS.getProvider();

    @Override
    public void execute(AbilityContext abilityContext) {
        Player player = abilityContext.player();

        Location center = player.getLocation().add(0, 1, 0);

        double damage = abilityContext.damage();

        VisualEffectScheduler.schedule(0)
                .then(ctx -> {
                    modelProvider.playAnimation(DungeonWeaponsModule.getPlugin(),
                            player.getLocation(),
                            AnimationInfo.builder()
                                    .modelId("mf_class_witch_sneak_rightclick_st_vfx_inncircle")
                                    .looping(false)
                                    .removeAfterTicks(20 * 12)
                                    .scale(0.8)
                                    .build());
                    modelProvider.playAnimation(DungeonWeaponsModule.getPlugin(),
                            player.getLocation(),
                            AnimationInfo.builder()
                                    .modelId("mf_class_witch_holdshift_vfx")
                                    .looping(false)
                                    .removeAfterTicks(20 * 7)
                                    .scale(1.2)
                                    .build());

                    new BukkitRunnable() {

                        int timer = 0;

                        @Override
                        public void run() {
                            if (timer <= 4) {
                                timer++;
                                return;
                            }
                            if (timer >= 16) {
                                timer = 0;
                                cancel();
                                return;
                            }
                            KTrigUtils.drawParticleCircle(center, 10, 50, Particle.EXPLOSION);
                            KTrigUtils.getEntitiesInCylinder(player, center, 10, 4).stream()
                                    .filter(entity -> !(entity instanceof Display))
                                    .filter(entity -> entity instanceof LivingEntity)
                                    .map(entity -> (LivingEntity) entity)
                                    .forEach(entity -> entity.damage(damage, entity));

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
