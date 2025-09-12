package brcomkassin.dungeonsForge.forge.utils;

import brcomkassin.dungeonsForge.DungeonsForgeModule;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class ForgeItemUtils {

    public static boolean isActivateForgeItem(ItemStack item) {
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        return pdc.has(new NamespacedKey(DungeonsForgeModule.getPlugin(), "activate-forge-item"));
    }

    public static boolean isAForgeConfiguratorItem(ItemStack item) {
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        return pdc.has(new NamespacedKey(DungeonsForgeModule.getPlugin(), "activate-forge-item-configurator"));
    }

    public static void setActivateForgeItem(ItemStack item) {
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        pdc.set(new NamespacedKey(DungeonsForgeModule.getPlugin(), "activate-forge-item"),
                PersistentDataType.STRING, "true");
    }

    public static void setAForgeConfiguratorItem(ItemStack item) {
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        pdc.set(new NamespacedKey(DungeonsForgeModule.getPlugin(), "activate-forge-item-configurator"),
                PersistentDataType.STRING, "true");
    }

}
