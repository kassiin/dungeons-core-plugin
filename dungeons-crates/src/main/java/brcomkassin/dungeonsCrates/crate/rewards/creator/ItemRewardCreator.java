package brcomkassin.dungeonsCrates.crate.rewards.creator;

import brcomkassin.commons.utils.KItemBuilder;
import brcomkassin.dungeonsCrates.crate.rarity.RewardRarity;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import brcomkassin.dungeonsCrates.crate.rewards.types.ItemReward;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import java.util.List;

public class ItemRewardCreator implements IRewardCreator {

    @Override
    public Reward create(String id, RewardRarity rarity, ConfigurationSection section) {
        String itemPath = "item.";
        Material material = Material.valueOf(section.getString(itemPath + "material"));
        String displayName = section.getString(itemPath + "display-name");
        List<String> lore = section.getStringList(itemPath + "lore");

        ItemStack item = KItemBuilder.of(material)
                .setName(displayName)
                .setLore(lore)
                .build();

        return new ItemReward(id, rarity, displayName, item);
    }

}