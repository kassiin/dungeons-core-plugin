package brcomkassin.dungeonsCrates.crate.key;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.utils.CustomItemBuilder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import java.util.List;
import java.util.Optional;

@Data
@AllArgsConstructor
@Builder
public class KeyItem {

    private final String id;
    private final String displayName;
    private final String crateIdModel;
    private final String modelId;
    private final List<String> lore;

    public Optional<ItemStack> buildItemStack() {
        return CustomItemBuilder.buildFromCustomStack(modelId, displayName, lore, meta -> {
            meta.getPersistentDataContainer()
                    .set(new NamespacedKey(DungeonsCratesModule.getPlugin(), "crate_id"), PersistentDataType.STRING, crateIdModel);
        });
    }

}

