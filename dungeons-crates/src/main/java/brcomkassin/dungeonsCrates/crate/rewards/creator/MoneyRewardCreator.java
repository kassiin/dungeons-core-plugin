package brcomkassin.dungeonsCrates.crate.rewards.creator;

import brcomkassin.commons.utils.KItemBuilder;
import brcomkassin.dungeonsCrates.crate.rarity.RewardRarity;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import brcomkassin.dungeonsCrates.crate.rewards.types.MoneyReward;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class MoneyRewardCreator implements IRewardCreator {

    @Override
    public Reward create(String id, RewardRarity rarity, ConfigurationSection section) {
        double amount = section.getDouble("amount");
        String itemPath = "item.";
        String displayName = section.getString(itemPath + "display-name");
        Material material = Material.valueOf(section.getString(itemPath + "material", Material.GOLD_INGOT.name()));
        List<String> lore = section.getStringList(itemPath + "lore");

        ItemStack displayItem = KItemBuilder.of(material)
                .setName(displayName)
                .setLore(lore)
                .build();

        return new MoneyReward(id, rarity, displayName, amount, displayItem);
    }

}