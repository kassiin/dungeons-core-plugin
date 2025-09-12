package brcomkassin.dungeonsVisualEffectsLib.bettermodel;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsVisualEffectsLib.api.IActiveModel;
import brcomkassin.dungeonsVisualEffectsLib.api.IAnimatedEntity;
import brcomkassin.dungeonsVisualEffectsLib.api.IModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import kr.toxicity.model.api.BetterModel;
import kr.toxicity.model.api.data.renderer.ModelRenderer;
import kr.toxicity.model.api.tracker.EntityTracker;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.Optional;

public class BetterModelFacade implements IModelProvider {

    @Override
    public Optional<IAnimatedEntity> loadModel(Entity entity, String modelId, double scale) {
        Optional<ModelRenderer> optionalModelRenderer = BetterModel.model(modelId);

        if (optionalModelRenderer.isPresent()) {
            EntityTracker tracker = BetterModel.model(modelId)
                    .map(r -> r.getOrCreate(entity))
                    .get();
            return Optional.of(new BetterModelsEntityAdapter(tracker));
        }
        return Optional.empty();
    }

    @Override
    public Optional<Entity> playAnimation(JavaPlugin plugin, Location location, AnimationInfo animationInfo) {
        Entity baseEntity = defaultBaseEntity(location);

        Optional<IAnimatedEntity> optionalAnimatedEntity = loadModel(baseEntity, animationInfo.getModelId(), animationInfo.getScale());

        if (optionalAnimatedEntity.isEmpty()) {
            baseEntity.remove();
            return Optional.empty();
        }

        IAnimatedEntity animatedEntity = optionalAnimatedEntity.get();
        Optional<IActiveModel> optionalActiveModel = animatedEntity.getModel(animationInfo.getModelId());

        if (optionalActiveModel.isPresent()) {
            IActiveModel activeModel = optionalActiveModel.get();
            activeModel.playAnimation(
                    animationInfo.getAnimationId(),
                    animationInfo.getSpeed(),
                    animationInfo.isLooping()
            );

            activeModel.setScale(animationInfo.getScale());

            if (animationInfo.getRemoveAfterTicks() > 0) {
                plugin.getServer().getScheduler().runTaskLater(plugin, task -> {
                    if (baseEntity.isValid()) {
                        animatedEntity.destroy();
                        baseEntity.remove();
                    }
                }, animationInfo.getRemoveAfterTicks());
            }
        }
        return Optional.of(baseEntity);
    }

    @Override
    public ItemDisplay defaultBaseEntity(Location spawnLocation, Location targetLocation) {
        ItemDisplay baseEntity = (ItemDisplay) spawnLocation.getWorld().spawnEntity(spawnLocation, EntityType.ITEM_DISPLAY);
        baseEntity.setInvulnerable(true);
        baseEntity.setGravity(false);
        baseEntity.setCustomNameVisible(false);
        // baseEntity.setInvisible(true);
        baseEntity.setItemStack(new ItemStack(Material.AIR));
        baseEntity.setPersistent(true);
        baseEntity.setSilent(true);
        baseEntity.setGlowing(false);
        baseEntity.setPersistent(true);

        if (targetLocation != null) {
            Vector direction = targetLocation.toVector().subtract(spawnLocation.toVector()).normalize();
            double yaw = Math.toDegrees(Math.atan2(-direction.getX(), direction.getZ()));
            double pitch = Math.toDegrees(Math.asin(-direction.getY()));
            baseEntity.setRotation((float) yaw, (float) pitch);
        }
        return baseEntity;
    }

    @Override
    public Optional<ModelRenderer> getModel(Entity entity, String modelId) {
        return Optional.of(BetterModel.model(modelId).get());
    }

    @Override
    public ItemDisplay defaultBaseEntity(Location spawnLocation) {
        return defaultBaseEntity(spawnLocation, null);
    }

    private static class BetterModelsEntityAdapter implements IAnimatedEntity {
        private final EntityTracker entityTracker;

        public BetterModelsEntityAdapter(EntityTracker entityTracker) {
            this.entityTracker = entityTracker;
        }

        @Override
        public Entity getBaseEntity() {
            return entityTracker.sourceEntity();
        }

        @Override
        public Optional<IActiveModel> getModel(String modelId) {
            return Optional.of(new BetterModelsActiveModelAdapter(this.entityTracker));
        }

        @Override
        public void destroy() {
            getBaseEntity().remove();
            entityTracker.despawn();
        }
    }

    private static class BetterModelsActiveModelAdapter implements IActiveModel {
        private final EntityTracker tracker;

        public BetterModelsActiveModelAdapter(EntityTracker tracker) {
            this.tracker = tracker;
        }

        @Override
        public void playAnimation(String animationId, double speed, boolean looping) {
            tracker.animate(animationId);
        }

        @Override
        public void setScale(double scale) {
            tracker.scaler(tracker.scaler().multiply((float) scale));
        }
    }
}