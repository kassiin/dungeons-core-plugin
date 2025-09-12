package brcomkassin.dungeonsCrates.crate.factory;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.CrateItem;
import brcomkassin.dungeonsCrates.crate.CrateVisual;
import brcomkassin.dungeonsCrates.crate.animation.AnimationSequence;
import brcomkassin.dungeonsCrates.crate.animation.CrateAnimationFactory;
import brcomkassin.dungeonsCrates.crate.key.KeyItem;
import brcomkassin.dungeonsCrates.crate.rarity.CrateRarity;
import brcomkassin.dungeonsCrates.crate.rewards.CrateRewardChance;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import brcomkassin.dungeonsCrates.crate.rewards.RewardChanceService;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CrateFactory {

    private final GenericRegistry<String, Reward> rewardRegistry;
    private final GenericRegistry<String, Crate> crateRegistry;
    private final GenericRegistry<String, KeyItem> keyRegistry;
    private final RewardChanceService normalizer;
    private final CrateAnimationFactory animationFactory;

    public CrateFactory(GenericRegistry<String, Reward> rewardRegistry,
                        GenericRegistry<String, Crate> crateRegistry,
                        GenericRegistry<String, KeyItem> keyRegistry,
                        RewardChanceService normalizer, CrateAnimationFactory animationFactory) {
        this.rewardRegistry = rewardRegistry;
        this.crateRegistry = crateRegistry;
        this.keyRegistry = keyRegistry;
        this.normalizer = normalizer;
        this.animationFactory = animationFactory;
    }

    public Crate create(String id, ConfigurationSection section) {
        String name = section.getString("item.display-name");
        String materialName = section.getString("item.material");
        List<String> lore = section.getStringList("item.lore");
        String modelId = section.getString("item.model-id");

        String modelIdKey = section.getString("key.model-id");
        List<String> loreKey = section.getStringList("key.lore");
        String displayNameKey = section.getString("key.display-name");

        if (name == null || materialName == null) {
            KColoredLogger.info("Item data for crate " + id + " is incomplete. 'display-name' or 'material' is missing.");
            return null;
        }

        Material material;
        try {
            material = Material.valueOf(materialName);
        } catch (IllegalArgumentException e) {
            KColoredLogger.info("Material type for crate " + id + " is invalid: " + materialName);
            return null;
        }

        CrateItem crateItem = CrateItem.builder()
                .displayName(name)
                .material(material)
                .lore(lore)
                .modelId(modelId)
                .build();

        KeyItem keyItem = KeyItem.builder()
                .displayName(displayNameKey)
                .crateIdModel(modelId)
                .modelId(modelIdKey)
                .lore(loreKey)
                .id(id)
                .build();

        AnimationSequence sequence = animationFactory.loadAnimations(section.getConfigurationSection("visual"));

        CrateVisual visual = CrateVisual.builder()
                .modelId(section.getString("visual.model-id"))
                .animationId(section.getString("visual.animation-id", "open"))
                .particleColor(section.getString("visual.particle-color"))
                .animationSequence(sequence)
                .build();

        String rarityName = section.getString("rarity");
        CrateRarity rarity;

        try {
            rarity = CrateRarity.valueOf(rarityName);
        } catch (IllegalArgumentException e) {
            KColoredLogger.info("Rarity for crate " + id + " is invalid: " + rarityName);
            return null;
        }

        List<CrateRewardChance> rewards = new ArrayList<>();
        if (!section.getMapList("rewards").isEmpty()) {
            for (Map<?, ?> rewardData : section.getMapList("rewards")) {
                Object rewardIdObj = rewardData.get("reward_id");

                if (rewardIdObj instanceof String rewardId) {
                    double chance = ((Number) rewardData.get("chance")).doubleValue();
                    Reward reward = rewardRegistry.get(rewardId);
                    if (reward != null) {
                        rewards.add(new CrateRewardChance(reward, chance));
                    } else {
                        KColoredLogger.error("Reward with id " + rewardId + " not found in registry.");
                    }
                } else {
                    KColoredLogger.error("Invalid or missing 'reward_id' in a reward entry for crate " + id);
                }
            }
        } else {
            KColoredLogger.error("No rewards found for crate " + id + ". Skipping...");
        }

        List<CrateRewardChance> normalizedRewards = normalizer.normalizeChances(rewards);

        Crate crate = Crate.builder()
                .id(id)
                .name(name)
                .crateItem(crateItem)
                .crateVisual(visual)
                .crateRarity(rarity)
                .key(keyItem)
                .rewardChances(normalizedRewards)
                .build();

        crateRegistry.register(modelId, crate);
        keyRegistry.register(modelIdKey, keyItem);
        return crate;
    }
}