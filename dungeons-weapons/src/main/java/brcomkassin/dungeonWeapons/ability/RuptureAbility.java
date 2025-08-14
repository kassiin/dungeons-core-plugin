package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonsVisualEffectsLib.modelengine.ModelEngineHandler;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.Optional;

public class RuptureAbility extends WeaponAbility {
    @Override
    public void execute(AbilityContext abilityContext) {
        Player player = abilityContext.player();
        ItemDisplay display = ModelEngineHandler.defaultBaseEntity(player.getLocation());
        display.getLocation().setDirection(player.getLocation().getDirection());
        ModeledEntity modeledEntity = ModelEngineHandler.loadModel(display, "vicious_strike_1", 1.5);

        if (modeledEntity == null) {
            display.remove();
            return;
        }
        Optional<ActiveModel> optionalActiveModel = ModelEngineHandler.activeModel(modeledEntity, "vicious_strike_1");

        if (optionalActiveModel.isEmpty()) {
            modeledEntity.destroy();
            display.remove();
            return;
        }

        ActiveModel activeModel = optionalActiveModel.get();
        AnimationHandler animationHandler = activeModel.getAnimationHandler();
        animationHandler.playAnimation("animation", 0.3, 0.3, 0.3, false);

        Location origin = display.getLocation();
        Vector direction = origin.getDirection().normalize();

        Vector right = direction.clone().crossProduct(new Vector(0, 1, 0)).normalize();
        Vector localUp = right.clone().crossProduct(direction).normalize();

        Collection<Entity> nearbyEntities = player.getWorld().getNearbyEntities(origin, 12, 12, 12);

        double damageAmount = 6.0;

        for (Entity entity : nearbyEntities) {
            if (entity.equals(player) || entity.equals(display) || !(entity instanceof LivingEntity livingEntity)) {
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

        Bukkit.getScheduler().runTaskLater(DungeonWeaponsModule.getPlugin(), () -> {
            if (display != null) {
                display.remove();
            }
        }, 50L);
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
