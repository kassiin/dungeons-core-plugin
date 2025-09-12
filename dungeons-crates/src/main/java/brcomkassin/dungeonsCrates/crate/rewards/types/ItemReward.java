package brcomkassin.dungeonsCrates.crate.rewards.types;

import brcomkassin.dungeonsCrates.crate.rarity.RewardRarity;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import lombok.Data;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Data
public class ItemReward implements Reward {
    private final String id;
    private final RewardRarity rarity;
    private final String displayName;
    private final ItemStack item;

    @Override
    public void give(Player player) {
        player.getInventory().addItem(item);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public RewardRarity getRarity() {
        return rarity;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public ItemStack getDisplayItem() {
        return item;
    }

}
