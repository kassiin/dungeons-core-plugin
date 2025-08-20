package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonsVisualEffectsLib.api.IModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.api.ModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.Optional;

public class RuptureAbility extends WeaponAbility {
    private final IModelProvider modelProvider = ModelProvider.BETTER_MODELS.getProvider();

    @Override
    public void execute(AbilityContext abilityContext) {
        Player player = abilityContext.player();
        Location origin = player.getLocation().add(0, 1, 0);

        Optional<Entity> optionalEffectEntity = modelProvider.playAnimation(
                DungeonWeaponsModule.getPlugin(),
                origin,
                AnimationInfo.builder()
                        .modelId("vicious_strike_1")
                        .animationId("animation")
                        .looping(false)
                        .removeAfterTicks(50L)
                        .scale(1.5)
                        .build()
        );

        Vector direction = origin.getDirection().normalize();

        Vector right = direction.clone().crossProduct(new Vector(0, 1, 0)).normalize();
        Vector localUp = right.clone().crossProduct(direction).normalize();

        Collection<Entity> nearbyEntities = player.getWorld().getNearbyEntities(origin, 12, 12, 12);

        double damageAmount = 6.0;

        for (Entity entity : nearbyEntities) {
            if (entity.equals(player) || optionalEffectEntity.isPresent() && entity.equals(optionalEffectEntity.get()) || !(entity instanceof LivingEntity livingEntity)) {
                continue;
            }

            Vector toEntity = entity.getLocation().toVector().subtract(origin.toVector());

            double forwardDist = toEntity.dot(direction);
            if (forwardDist < 0 || forwardDist > 10.0) {
                continue;
            }

            double sideDist = toEntity.dot(right);
            if (Math.abs(sideDist) > 1.5) {
                continue;
            }

            double upDist = toEntity.dot(localUp);
            if (upDist < -1.0 || upDist > 2.0) {
                continue;
            }
            livingEntity.damage(damageAmount, player);

            double horizontalPushStrength = 0.8;
            double verticalPushStrength = 0.5;

            Vector pushDirection = right.clone().multiply(Math.signum(sideDist));

            Vector pushVector = pushDirection.multiply(horizontalPushStrength);
            pushVector.setY(verticalPushStrength);
            livingEntity.setVelocity(livingEntity.getVelocity().add(pushVector));
        }
    }

    @Override
    public String getId() {
        return "Rupture";
    }

    @Override
    public String getDisplayName() {
        return "Rupture";
    }

}
