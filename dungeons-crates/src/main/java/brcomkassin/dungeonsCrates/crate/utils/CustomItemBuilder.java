package brcomkassin.dungeonsCrates.crate.utils;

import brcomkassin.commons.utils.KItemBuilder;
import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class CustomItemBuilder {

    public static Optional<ItemStack> buildFromCustomStack(String modelId,
                                                           String displayName,
                                                           List<String> lore,
                                                           Consumer<ItemMeta> metaModifier) {
        if (modelId != null) {
            CustomStack stack = CustomStack.getInstance(modelId);
            if (stack != null) {
                ItemStack item = KItemBuilder.of(stack.getItemStack())
                        .setName(displayName)
                        .setLore(lore)
                        .build();

                ItemMeta meta = item.getItemMeta();
                if (meta != null && metaModifier != null) {
                    metaModifier.accept(meta);
                    item.setItemMeta(meta);
                }
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

}
