package brcomkassin.dungeonsCrates.crate.rewards;

import brcomkassin.dungeonsCrates.crate.rarity.RewardRarity;
import brcomkassin.dungeonsCrates.crate.rewards.creator.IRewardCreator;
import brcomkassin.dungeonsCrates.crate.rewards.creator.ItemRewardCreator;
import brcomkassin.dungeonsCrates.crate.rewards.creator.MoneyRewardCreator;
import brcomkassin.dungeonsCrates.crate.rewards.creator.WeaponRewardCreator;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.Map;

public class RewardFactory {

    private final Map<String, IRewardCreator> rewardCreators = new HashMap<>();

    public RewardFactory() {
        rewardCreators.put("ITEM", new ItemRewardCreator());
        rewardCreators.put("MONEY", new MoneyRewardCreator());
        rewardCreators.put("WEAPON", new WeaponRewardCreator());
    }

    public Reward create(String id, ConfigurationSection section) {
        String type = section.getString("type", "ITEM").toUpperCase();

        RewardRarity rarity = RewardRarity.valueOf(section.getString("rarity", "COMMON").toUpperCase());

        IRewardCreator creator = rewardCreators.get(type);

        if (creator == null) throw new IllegalArgumentException("Tipo de recompensa inválido: " + type);

        return creator.create(id, rarity, section);
    }

}