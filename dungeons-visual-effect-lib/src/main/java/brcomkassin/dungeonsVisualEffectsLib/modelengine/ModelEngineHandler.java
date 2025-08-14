package brcomkassin.dungeonsVisualEffectsLib.modelengine;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import com.ticxo.modelengine.api.generator.parser.ModelParser;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ModelEngineHandler {

    private final static Map<UUID, Entity> entities = new HashMap<>();

    /**
     * Spawna e anima um modelo em uma localização específica usando uma configuração predefinida.
     * Este método agora delega a criação e carregamento do modelo para o método 'loadModel'.
     *
     * @param location      A localização onde a animação deve ocorrer.
     * @param animationInfo O objeto contendo todos os parâmetros da animação.
     * @return Um Optional contendo o ActiveModel se a operação for bem-sucedida, caso contrário, um Optional vazio.
     */
    public static Optional<Entity> playAnimation(JavaPlugin plugin, Location location, AnimationInfo animationInfo) {
        return playAnimation(plugin, location, animationInfo, defaultBaseEntity(location));
    }

    public static Optional<Entity> playAnimation(JavaPlugin plugin, Location location, AnimationInfo animationInfo, Entity baseEntity) {
        if (location == null || location.getWorld() == null) {
            KColoredLogger.error("Localização inválida fornecida para playAnimation.");
            return Optional.empty();
        }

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

        ModeledEntity modeledEntity = loadModel(baseEntity, animationInfo.getModelId(), animationInfo.getScale());

        if (modeledEntity == null) {
            baseEntity.remove();
            return Optional.empty();
        }

        ActiveModel activeModel = modeledEntity.getModels().get(animationInfo.getModelId());

        if (activeModel == null) {
            KColoredLogger.error("Falha crítica: O modelo " + animationInfo.getModelId() + " foi carregado mas não encontrado no mapa de modelos da entidade.");
            modeledEntity.destroy();
            return Optional.empty();
        }
        AnimationHandler animationHandler = activeModel.getAnimationHandler();

        animationHandler.playAnimation(
                animationInfo.getAnimationId(),
                animationInfo.getLerpIn(),
                animationInfo.getLerpOut(),
                animationInfo.getSpeed(),
                animationInfo.isLooping()
        );

        if (animationInfo.getRemoveAfterTicks() > 0) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    try {
                        if (!modeledEntity.isDestroyed()) {
                            ModelEngineEntityCache.unregister(baseEntity.getUniqueId());
                            modeledEntity.destroy();
                            baseEntity.remove();
                        }

                    } catch (Exception ignore) {
                    }
                }
            }.runTaskLater(plugin, animationInfo.getRemoveAfterTicks());
        }

        return Optional.of(baseEntity);
    }

    /**
     * Carrega um modelo do ModelEngine e o anexa a uma entidade existente.
     *
     * @param entity  A entidade que servirá de base para o modelo.
     * @param modelId O ID do modelo a ser carregado.
     * @param scale   A escala a ser aplicada ao modelo.
     * @return A ModeledEntity configurada, ou null se o carregamento falhar.
     */
    public static ModeledEntity loadModel(Entity entity, String modelId, double scale) {
        ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(entity);
        ActiveModel activeModel = ModelEngineAPI.createActiveModel(modelId);

        if (activeModel == null) {
            KColoredLogger.error("Não foi possível criar uma instância do ActiveModel para o ID: " + modelId);
            return null;
        }

        activeModel.setScale(scale);
        modeledEntity.addModel(activeModel, true);
        modeledEntity.setBaseEntityVisible(false);

        return modeledEntity;
    }

    public static Optional<ActiveModel> activeModel(ModeledEntity modeledEntity, String modelId) {
        if (modeledEntity == null) return Optional.empty();
        return modeledEntity.getModel(modelId);
    }

    public static ItemDisplay defaultBaseEntity(Location location) {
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

    public static Entity getEntity(UUID uuid) {
        return entities.get(uuid);
    }
}