package brcomkassin.dungeonsCrates.crate;

import brcomkassin.dungeonsCrates.crate.key.KeyItem;
import brcomkassin.dungeonsCrates.crate.rarity.CrateRarity;
import brcomkassin.dungeonsCrates.crate.rewards.CrateRewardChance;
import lombok.Builder;
import lombok.Data;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Optional;

@Data
@Builder
public class Crate {
    private final String id;
    private final String name;
    private final CrateItem crateItem;
    private final CrateVisual crateVisual;
    private final CrateRarity crateRarity;
    private final KeyItem key;
    private final List<CrateRewardChance> rewardChances;

    public Optional<ItemStack> buildItemStack() {
        return crateItem.buildItemStack();
    }

}
