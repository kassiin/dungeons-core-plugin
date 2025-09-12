package brcomkassin.dungeonsVisualEffectsLib.api;

import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import kr.toxicity.model.api.BetterModel;
import kr.toxicity.model.api.data.renderer.ModelRenderer;
import kr.toxicity.model.api.tracker.EntityTracker;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;

public interface IModelProvider {
    Optional<IAnimatedEntity> loadModel(Entity entity, String modelId, double scale);

    Entity defaultBaseEntity(Location location);

    default Entity defaultBaseEntity(Location spawnLocation, Location targetLocation) {
        return null;
    }

    default Optional<ModelRenderer> getModel(Entity entity, String modelId) {
        return Optional.empty();
    }

    Optional<Entity> playAnimation(JavaPlugin plugin, Location location, AnimationInfo animationInfo);
}