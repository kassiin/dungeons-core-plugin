package brcomkassin.dungeonsCrates.crate.service;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.animation.AnimationSequence;
import brcomkassin.dungeonsCrates.crate.controller.CrateController;
import brcomkassin.dungeonsCrates.crate.events.CrateOpenEvent;
import brcomkassin.dungeonsCrates.crate.key.KeyItem;
import brcomkassin.dungeonsCrates.crate.rewards.CrateRewardChance;
import brcomkassin.dungeonsCrates.crate.rewards.RewardChanceService;
import brcomkassin.dungeonsCrates.crate.utils.CrateItemUtils;
import brcomkassin.dungeonsCrates.crate.utils.CrateSecurity;
import brcomkassin.dungeonsVisualEffectsLib.api.IActiveModel;
import brcomkassin.dungeonsVisualEffectsLib.api.IAnimatedEntity;
import brcomkassin.dungeonsVisualEffectsLib.api.IModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.api.ModelProvider;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.DeathProtection;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Collections;
import java.util.Optional;

public class CrateService {
    private final GenericRegistry<String, Crate> crateRegistry;
    private final GenericRegistry<String, KeyItem> keyRegistry;
    private final CrateController crateController;
    private final RewardChanceService normalizer;

    public CrateService(GenericRegistry<String, Crate> crateRegistry,
                        GenericRegistry<String, KeyItem> keyRegistry,
                        CrateController crateController,
                        RewardChanceService normalizer) {
        this.crateRegistry = crateRegistry;
        this.keyRegistry = keyRegistry;
        this.crateController = crateController;
        this.normalizer = normalizer;
    }

    public void openCrate(Player player, Crate crate, Entity entity) {
        if (CrateSecurity.isAlreadyOpened(entity.getUniqueId())) return;

        IModelProvider provider = ModelProvider.BETTER_MODELS.getProvider();
        Optional<IAnimatedEntity> iAnimatedEntity = provider.loadModel(entity, crate.getCrateVisual().getModelId(), 1);

        AnimationSequence sequence = crate.getCrateVisual().getAnimationSequence();

        CrateRewardChance rewardChance = normalizer.getRandomReward(crate.getRewardChances());

        Bukkit.getPluginManager().callEvent(new CrateOpenEvent(player, crate, entity, rewardChance));

        sequence.play(entity, player, rewardChance, animation -> {

            if (!CrateSecurity.isAlreadyOpened(entity.getUniqueId())) {
                iAnimatedEntity.ifPresent(animatedEntity -> {
                    Optional<IActiveModel> model = animatedEntity.getModel(crate.getCrateVisual().getModelId());
                    model.ifPresent(a -> a.playAnimation(crate.getCrateVisual().getAnimationId(), 1, false));
                    CrateSecurity.markOpened(entity.getUniqueId());
                    CrateItemUtils.consumeKey(player);
                });
            }

            if (animation.isShouldRemoveEntity()) {
                Bukkit.getScheduler().runTaskLater(DungeonsCratesModule.getPlugin(),
                        entity::remove, animation.getRemoveDelay());
            }

            if (animation.isShouldGiveReward()) {
                Bukkit.getScheduler().runTaskLater(DungeonsCratesModule.getPlugin(),
                        () -> rewardChance.getReward().give(player),
                        animation.getRewardDelay());
            }
        });
    }

    public Optional<Crate> giveCrateToPlayer(Player target, String crateId) {
        Crate crate = crateRegistry.get(crateId);

        if (crate == null) return Optional.empty();

        KeyItem keyItem = keyRegistry.get(crate.getKey().getModelId());

        if (keyItem != null) {
            Optional<ItemStack> itemStack = keyItem.buildItemStack();
            itemStack.ifPresent(item -> target.getInventory().addItem(item));
        }

        crate.buildItemStack().ifPresent(stack -> {
            DeathProtection dp = DeathProtection.deathProtection(Collections.emptyList());
            stack.setData(DataComponentTypes.DEATH_PROTECTION, dp);
            target.getInventory().addItem(stack);
        });

        return Optional.of(crate);
    }

    public void summonCrate(Location location, Crate crate, Location playerLocation) {
        IModelProvider provider = ModelProvider.BETTER_MODELS.getProvider();
        Entity entity = provider.defaultBaseEntity(location.add(0.5, 1, 0.5), playerLocation);

        Optional<IAnimatedEntity> iAnimatedEntity = provider.loadModel(entity, crate.getCrateVisual().getModelId(), 1);

        iAnimatedEntity.ifPresent(animatedEntity -> {
            PersistentDataContainer persistentDataContainer = animatedEntity.getBaseEntity().getPersistentDataContainer();
            persistentDataContainer.set(new NamespacedKey(DungeonsCratesModule.getPlugin(), crate.getId()),
                    PersistentDataType.STRING, crate.getCrateVisual().getModelId());

            persistentDataContainer.set(new NamespacedKey(DungeonsCratesModule.getPlugin(), "entity_id"),
                    PersistentDataType.STRING, animatedEntity.getBaseEntity().getUniqueId().toString());
        });
    }

    public void reload() {
        crateController.reload();
    }

}