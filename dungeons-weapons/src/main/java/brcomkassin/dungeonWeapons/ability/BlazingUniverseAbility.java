package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonsVisualEffectsLib.api.IModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.api.ModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class BlazingUniverseAbility extends WeaponAbility {

    private final IModelProvider modelProvider = ModelProvider.BETTER_MODELS.getProvider();

    @Override
    public void execute(AbilityContext abilityContext) {
        Player player = abilityContext.player();
        double damage = abilityContext.damage();

        Vector direction = player.getLocation().getDirection().normalize();

        double maxForward = 10;
        double maxBackward = 3;
        double maxSide = 1;
        double height = 3;

        VisualEffectScheduler.schedule(0).then(ctx -> {
            modelProvider.playAnimation(DungeonWeaponsModule.getPlugin(),
                    player.getLocation().add(0, 0.9, 0),
                    AnimationInfo.builder()
                            .modelId("blazing_universe_1")
                            .animationId("animation")
                            .scale(1.2)
                            .removeAfterTicks(20)
                            .build());
        }).run(player.getLocation());

        player.getWorld().getNearbyEntities(player.getLocation(), maxForward, height, maxForward)
                .stream()
                .filter(e -> e instanceof LivingEntity && e != player)
                .map(e -> (LivingEntity) e)
                .filter(entity -> {
                    Vector rel = entity.getLocation().toVector().subtract(player.getLocation().toVector());

                    double forwardDist = rel.dot(direction);
                    if (forwardDist < -maxBackward || forwardDist > maxForward) return false;

                    Vector sideDir = direction.clone().crossProduct(new Vector(0, 1, 0)).normalize();
                    double sideDist = Math.abs(rel.dot(sideDir));
                    if (sideDist > maxSide) return false;

                    double yDist = Math.abs(rel.getY());
                    return !(yDist > height);
                })
                .forEach(entity -> {
                    Vector pushBack = direction.clone().multiply(1.5);
                    pushBack.setY(0.7);
                    entity.setVelocity(pushBack);
                    entity.setFireTicks(20 * 4);
                });
    }

    @Override
    public String getId() {
        return "Blazing-Universe";
    }

    @Override
    public String getDisplayName() {
        return "Blazing_Universe";
    }

}
