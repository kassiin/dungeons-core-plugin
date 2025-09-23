package brcomkassin.dungeonsForge.forge.utils;

import brcomkassin.dungeonsForge.DungeonsForgeModule;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class ForgeItemUtils {

    public static final String ACTIVATE_FORGE_ITEM_KEY = "activate-forge-item";
    public static final String ACTIVATE_FORGE_CONFIGURATOR_ITEM_KEY = "activate-forge-item-configurator";

    public static boolean isActivateForgeItem(ItemStack item) {
        if (item.getItemMeta() == null) return false;

        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        return pdc.has(new NamespacedKey(DungeonsForgeModule.getPlugin(), ACTIVATE_FORGE_ITEM_KEY));
    }

    public static boolean isAForgeConfiguratorItem(ItemStack item) {
        if (item.getItemMeta() == null) return false;

        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        return pdc.has(new NamespacedKey(DungeonsForgeModule.getPlugin(), ACTIVATE_FORGE_CONFIGURATOR_ITEM_KEY));
    }

    public static ItemStack setAForgeConfiguratorItem(ItemStack item, String forgeKey) {
        ItemMeta meta = item.getItemMeta();

        PersistentDataContainer pdc = meta.getPersistentDataContainer();

        pdc.set(new NamespacedKey(DungeonsForgeModule.getPlugin(), ACTIVATE_FORGE_CONFIGURATOR_ITEM_KEY),
                PersistentDataType.STRING, forgeKey);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack setActivateForgeItem(ItemStack item, String forgeKey) {
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(new NamespacedKey(DungeonsForgeModule.getPlugin(), ACTIVATE_FORGE_ITEM_KEY),
                PersistentDataType.STRING, forgeKey);
        item.setItemMeta(meta);
        return item;
    }

    public static String getKeyItem(ItemStack item, String key) {
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        return pdc.get(new NamespacedKey(DungeonsForgeModule.getPlugin(), key), PersistentDataType.STRING);
    }

}
