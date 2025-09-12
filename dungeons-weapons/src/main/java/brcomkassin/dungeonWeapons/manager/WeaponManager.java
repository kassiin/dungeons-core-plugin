package brcomkassin.dungeonWeapons.manager;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KPDCUtil;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.cache.WeaponCache;
import brcomkassin.dungeonWeapons.registry.WeaponRegistry;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.data.WeaponData;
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
        if (!isWeapon(itemStack)) {
            //   KColoredLogger.info("Item is not a weapon");
            return null;
        }
        WeaponData weaponData = WeaponSerializer.readFromItem(itemStack);

        if (weaponData != null) {
            //    KColoredLogger.info("weaponData: " + weaponData.getId());
        }
        //KColoredLogger.info("-------------------------");
        //KColoredLogger.info("WeaponData: " + weaponData);
        //KColoredLogger.info("-------------------------");

        if (weaponData == null) return null;

        //  KColoredLogger.info("searching for weapon in cache: " + weaponData.getId());

        Weapon cached = WeaponCache.getWeaponFromCache(weaponData.getId());

        //øKColoredLogger.info("data: " + weaponData.getId());

        if (cached == null) {
            //     KColoredLogger.info("weapon not found in cache: " + weaponData.getId());
        }

        if (cached != null) {
            // KColoredLogger.info("cached: " + cached.getId());
            // KColoredLogger.info("weapon found in cache: " + weaponData.getId());
            return cached;
        }
        Weapon weapon = WeaponRegistry.create(weaponData);

        // if (weapon == null) {
        //     KColoredLogger.info("Weapon is null");
        //     weapon = new WeaponInstance(weaponData);
        // }
        //KColoredLogger.info("-------------------------");
        //KColoredLogger.info("Weapon: " + weapon);
        //KColoredLogger.info("-------------------------");

        WeaponCache.addWeaponToCache(weapon);
        //  KColoredLogger.info("weapon added to cache: " + weaponData.getId());
        return weapon;
    }

    public Weapon getWeapon(String type) {
        Weapon weapon = WeaponRegistry.create(type);
        //   KColoredLogger.info("Weapon created: " + weapon.getId());
        return weapon;
    }

    public boolean isWeapon(ItemStack itemStack) {
        return KPDCUtil.hasPDC(itemStack, DungeonWeaponsModule.getWEAPON_KEY());
    }

}
