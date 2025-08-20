package brcomkassin.dungeonsVisualEffectsLib.api;


import org.bukkit.entity.Entity;
import java.util.Optional;

public interface IAnimatedEntity {
    Entity getBaseEntity();
    Optional<IActiveModel> getModel(String modelId);
    void destroy();
}
