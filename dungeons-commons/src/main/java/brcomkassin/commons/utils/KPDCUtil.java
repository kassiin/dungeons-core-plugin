package brcomkassin.commons.utils;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class KPDCUtil {

    public static ItemStack savePDC(ItemStack itemStack, NamespacedKey key, String value) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return null;
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, value);

        itemStack.setItemMeta(meta);
        return itemStack;
    }

    public static String readPDC(ItemStack itemStack, NamespacedKey key) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return null;
        return meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    public static void removePDC(ItemStack itemStack, NamespacedKey key) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().remove(key);
        itemStack.setItemMeta(meta);
    }

    public static boolean hasPDC(ItemStack itemStack, NamespacedKey key) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return false;
        return meta.getPersistentDataContainer().has(key, PersistentDataType.STRING);
    }

    public static String getUUID(ItemStack itemStack, JavaPlugin plugin) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return null;

        NamespacedKey key = new NamespacedKey(plugin, "weapon_id");
        return meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    public static ItemStack setUUID(ItemStack itemStack, JavaPlugin plugin, String uuid) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return null;

        NamespacedKey key = new NamespacedKey(plugin, "weapon_id");
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, uuid);

        itemStack.setItemMeta(meta);
        return itemStack;
    }

}
