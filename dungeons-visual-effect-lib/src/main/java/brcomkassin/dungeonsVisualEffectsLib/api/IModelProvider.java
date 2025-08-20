package brcomkassin.dungeonsVisualEffectsLib.api;

import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.Optional;

public interface IModelProvider {
    Optional<IAnimatedEntity> loadModel(Entity entity, String modelId, double scale);
    Entity defaultBaseEntity(Location location);
    Optional<Entity> playAnimation(JavaPlugin plugin, Location location, AnimationInfo animationInfo);
}