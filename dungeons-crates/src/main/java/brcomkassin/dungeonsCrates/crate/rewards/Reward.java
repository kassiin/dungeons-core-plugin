package brcomkassin.dungeonsCrates.crate.rewards;

import brcomkassin.dungeonsCrates.crate.rarity.RewardRarity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface Reward {
    void give(Player player);

    String getId();

    RewardRarity getRarity();

    String getDisplayName();

    ItemStack getDisplayItem();
}