package brcomkassin.dungeonsCrates.crate.utils;

import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

public final class CrateItemUtils {

    private static final String CRATE_KEY_NAME = "crate_id";

    private CrateItemUtils() {
    }

    public static @Nullable String extractCrateId(ItemStack item) {
        if (item == null || item.getType().isAir()) return null;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;

        PersistentDataContainer container = meta.getPersistentDataContainer();
        return container.get(
                new NamespacedKey(DungeonsCratesModule.getPlugin(), CRATE_KEY_NAME),
                PersistentDataType.STRING
        );
    }

    public static void consumeKey(Player player) {
        player.getInventory().getItemInMainHand().setAmount(player.getInventory().getItemInMainHand().getAmount() - 1);
    }

    public static boolean isCrateItem(ItemStack item) {
        return extractCrateId(item) != null;
    }

}