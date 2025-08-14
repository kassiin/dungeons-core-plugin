package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.ModelEngineAnimationCache;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonsVisualEffectsLib.modelengine.ModelEngineHandler;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Optional;

public class BloodBoundBarrierAbility extends WeaponAbility {

    @Override
    public void execute(AbilityContext abilityContext) {
        Player player = abilityContext.player();

        // Pig baseEntity1 = (Pig) player.getWorld().spawnEntity(player.getLocation(), EntityType.PIG);

        ItemDisplay baseEntity = ModelEngineHandler.defaultBaseEntity(player.getLocation());
        ModeledEntity modeledEntity = ModelEngineHandler.loadModel(baseEntity, "bloodbound_barrier", 1.5);

        if (modeledEntity == null) {
            baseEntity.remove();
            return;
        }

        Optional<ActiveModel> optionalActiveModel = ModelEngineHandler.activeModel(modeledEntity, "bloodbound_barrier");

        if (optionalActiveModel.isEmpty()) {
            baseEntity.remove();
            return;
        }

        ActiveModel activeModel = optionalActiveModel.get();

        AnimationHandler animationHandler = activeModel.getAnimationHandler();

        animationHandler.playAnimation("animation", 0.3, 0.3, 0.3, false);
        ModelEngineAnimationCache.add(player.getUniqueId());


    }

    @Override
    public String getId() {
        return "Blood-Bound-Barrier";
    }

    @Override
    public String getDisplayName() {
        return "Blood_Bound_Barrier";
    }

}
