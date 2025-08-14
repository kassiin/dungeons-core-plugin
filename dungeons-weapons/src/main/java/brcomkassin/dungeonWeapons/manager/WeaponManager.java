package brcomkassin.dungeonWeapons.manager;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KPDCUtil;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.cache.WeaponCache;
import brcomkassin.dungeonWeapons.registry.WeaponRegistry;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.data.WeaponData;
import brcomkassin.dungeonWeapons.weapon.data.WeaponInstance;
import brcomkassin.dungeonWeapons.weapon.data.WeaponSerializer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class WeaponManager {

    private static WeaponManager INSTANCE;
    private final JavaPlugin plugin;

    private WeaponManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public static WeaponManager of(JavaPlugin plugin) {
        if (INSTANCE == null) {
            INSTANCE = new WeaponManager(plugin);
        }
        return INSTANCE;
    }

    public Weapon getWeapon(ItemStack itemStack) {
        if (!isWeapon(itemStack)) return null;

        WeaponData weaponData = WeaponSerializer.readFromItem(plugin, itemStack);

      //  KColoredLogger.info("WeaponData: " + weaponData);

        if (weaponData == null) return null;

        Weapon cached = WeaponCache.getWeaponFromCache(weaponData.getId());
        if (cached != null) return cached;

        Weapon weapon = WeaponRegistry.create(weaponData.getGenericType(), weaponData);

        if (weapon == null) {
            KColoredLogger.info("Weapon is null");
            weapon = new WeaponInstance(weaponData);
        }

       // KColoredLogger.info("Weapon: " + weapon);

        WeaponCache.addWeaponToCache(weapon);
        return weapon;
    }


    public Weapon getWeapon(String type) {
        Weapon weapon = WeaponRegistry.create(type);
        return weapon;
    }

    public boolean isWeapon(ItemStack itemStack) {
        return KPDCUtil.hasPDC(itemStack, DungeonWeaponsModule.getWEAPON_KEY());
    }

}
