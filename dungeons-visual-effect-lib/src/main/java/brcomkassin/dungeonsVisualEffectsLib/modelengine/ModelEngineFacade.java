package brcomkassin.dungeonsVisualEffectsLib.modelengine;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsVisualEffectsLib.api.*;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import brcomkassin.dungeonsVisualEffectsLib.modelengine.cache.ModelEngineEntityCache;
import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;

public final class ModelEngineFacade implements IModelProvider {

    @Override
    public Optional<IAnimatedEntity> loadModel(Entity entity, String modelId, double scale) {
        ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(entity);
        ActiveModel activeModel = ModelEngineAPI.createActiveModel(modelId);

        if (activeModel == null) {
            KColoredLogger.error("Não foi possível criar uma instância do ActiveModel para o ID: " + modelId);
            return Optional.empty();
        }

        activeModel.setScale(scale);
        modeledEntity.addModel(activeModel, true);
        modeledEntity.setBaseEntityVisible(false);

        return Optional.of(new ModeledEntityAdapter(modeledEntity, entity));
    }

    @Override
    public Optional<Entity> playAnimation(JavaPlugin plugin, Location location, AnimationInfo animationInfo) {
        Entity baseEntity = defaultBaseEntity(location);

        Location adjustedLocation = location.clone();
        adjustedLocation.setYaw(adjustedLocation.getYaw() + animationInfo.getYawOffset());
        adjustedLocation.setY(adjustedLocation.getY() + 0.01);

        baseEntity.setInvulnerable(true);
        baseEntity.setGravity(false);
        baseEntity.setCustomNameVisible(false);
        baseEntity.setInvisible(true);
        baseEntity.setPersistent(true);
        baseEntity.setSilent(true);
        baseEntity.setGlowing(false);
        ModelEngineEntityCache.register(baseEntity.getUniqueId());

        Optional<IAnimatedEntity> optionalIAnimated = loadModel(baseEntity, animationInfo.getModelId(), animationInfo.getScale());

        if (optionalIAnimated.isEmpty()) {
            baseEntity.remove();
            return Optional.empty();
        }

        IAnimatedEntity iAnimatedEntity = optionalIAnimated.get();
        Optional<IActiveModel> optionalIActiveModel = iAnimatedEntity.getModel(animationInfo.getModelId());

        if (optionalIActiveModel.isEmpty()) {
            KColoredLogger.error("Falha crítica: O modelo " + animationInfo.getModelId() + " foi carregado mas não encontrado no mapa de modelos da entidade.");
            iAnimatedEntity.destroy();
            return Optional.empty();
        }

        IActiveModel iActiveModel = optionalIActiveModel.get();

        iActiveModel.playAnimation(
                animationInfo.getAnimationId(),
                animationInfo.getSpeed(),
                animationInfo.isLooping()
        );

        if (animationInfo.getRemoveAfterTicks() > 0) {
            Bukkit.getRegionScheduler().runDelayed(plugin, baseEntity.getLocation(), scheduledTask -> {
                try {
                    iAnimatedEntity.destroy();
                    baseEntity.remove();
                    ModelEngineEntityCache.unregister(baseEntity.getUniqueId());
                } catch (Exception ignore) {
                }
            }, animationInfo.getRemoveAfterTicks());
        }
        return Optional.of(baseEntity);
    }

    @Override
    public ItemDisplay defaultBaseEntity(Location location) {
        ItemDisplay baseEntity = (ItemDisplay) location.getWorld().spawnEntity(location, EntityType.ITEM_DISPLAY);
        baseEntity.setInvulnerable(true);
        baseEntity.setGravity(false);
        baseEntity.setCustomNameVisible(false);
        baseEntity.setItemStack(new ItemStack(Material.AIR));
        baseEntity.setPersistent(true);
        baseEntity.setSilent(true);
        baseEntity.setGlowing(false);
        return baseEntity;
    }

    private static class ModeledEntityAdapter implements IAnimatedEntity {
        private final Entity entity;
        private final ModeledEntity modeledEntity;

        public ModeledEntityAdapter(ModeledEntity modeledEntity, Entity entity) {
            this.modeledEntity = modeledEntity;
            this.entity = entity;
        }

        @Override
        public Entity getBaseEntity() {
            return this.entity;
        }

        @Override
        public Optional<IActiveModel> getModel(String modelId) {
            return modeledEntity.getModel(modelId).map(ActiveModelAdapter::new);
        }

        @Override
        public void destroy() {
            ModelEngineEntityCache.unregister(this.entity.getUniqueId());
            modeledEntity.destroy();
        }
    }

    private static class ActiveModelAdapter implements IActiveModel {
        private final ActiveModel activeModel;

        public ActiveModelAdapter(ActiveModel activeModel) {
            this.activeModel = activeModel;
        }

        @Override
        public void playAnimation(String animationId, double speed, boolean looping) {
            activeModel.getAnimationHandler().playAnimation(animationId, 0, 0, speed, looping);
        }

        @Override
        public void setScale(double scale) {
            activeModel.setScale(scale);
        }
    }
}