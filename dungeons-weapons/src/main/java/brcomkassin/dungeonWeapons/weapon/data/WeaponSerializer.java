package brcomkassin.dungeonWeapons.weapon.data;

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

public class WeaponSerializer {
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Component.class, KComponentAdapter.INSTANCE)
            .create();

    public static String serialize(Weapon weapon) {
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

    public static WeaponData readFromItem(ItemStack item) {
        if (item == null) {
            //      KColoredLogger.info("item is null");
            return null;
        }

        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            //       KColoredLogger.info("meta is null");
            return null;
        }

        String id = KPDCUtil.readPDC(item, DungeonWeaponsModule.getWEAPON_ID_KEY());

        if (id == null) {
            //     KColoredLogger.info("key is null");
            return null;
        }

        String key = KPDCUtil.readPDC(item, DungeonWeaponsModule.getWEAPON_KEY());

        if (key == null) {
            //    KColoredLogger.info("json is null");
            return null;
        }

        WeaponData deserialize = deserialize(key);
        //    KColoredLogger.info("deserialize: " + deserialize);
        return deserialize;
    }

}
