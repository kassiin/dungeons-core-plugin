package brcomkassin.dungeonWeapons.weapon.data;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KComponentAdapter;
import brcomkassin.commons.utils.KPDCUtil;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class WeaponSerializer {
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Component.class, KComponentAdapter.INSTANCE)
            .create();

    public static String serialize(JavaPlugin plugin, Weapon weapon) {
        //   KColoredLogger.info("plugin: " + plugin);
        WeaponData data = new WeaponData(weapon);
        //      KColoredLogger.info("data: " + data);
        return GSON.toJson(data);
    }

    public static WeaponData deserialize(String json) {
        try {
            return GSON.fromJson(json, WeaponData.class);
        } catch (JsonSyntaxException e) {
            throw new IllegalArgumentException("Failed to deserialize WeaponData: " + json, e);
        }
    }

    public static WeaponData readFromItem(JavaPlugin plugin, ItemStack item) {
        if (item == null) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;

        String key = KPDCUtil.readPDC(item, DungeonWeaponsModule.getWEAPON_ID_KEY());

        if (key == null) return null;

        String json = KPDCUtil.readPDC(item, DungeonWeaponsModule.getWEAPON_KEY());
        if (json == null) return null;
        WeaponData deserialize = deserialize(json);
      //  KColoredLogger.info("deserialize: " + deserialize);
        return deserialize;
    }

}
