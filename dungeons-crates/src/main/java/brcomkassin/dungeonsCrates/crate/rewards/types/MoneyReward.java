package brcomkassin.dungeonsCrates.crate.rewards.types;

import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.rarity.RewardRarity;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import lombok.Data;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Data
public class MoneyReward implements Reward {
    private final String id;
    private final RewardRarity rarity;
    private final String displayName;
    private final double amount;
    private final ItemStack displayItem;

    @Override
    public void give(Player player) {
        DungeonsCratesModule.getEconomyService().deposit(player.getUniqueId(), amount);
        KMessage.Chat.send(player, "&aVocê recebeu &e" + amount + " &aem moedas!");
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
        return displayItem;
    }

}
