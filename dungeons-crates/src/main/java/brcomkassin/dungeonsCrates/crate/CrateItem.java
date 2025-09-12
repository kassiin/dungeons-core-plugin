package brcomkassin.dungeonsCrates.crate;

import brcomkassin.dungeonsCrates.crate.utils.CustomItemBuilder;
import lombok.Builder;
import lombok.Data;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Optional;

@Data
@Builder
public class CrateItem {
    private final Material material;
    private final String displayName;
    private final List<String> lore;
    private ItemMeta meta;
    private final String modelId;

    public Optional<ItemStack> buildItemStack() {
        return CustomItemBuilder.buildFromCustomStack(modelId, displayName, lore, meta -> {
        });
    }

}
