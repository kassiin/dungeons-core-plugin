package brcomkassin.dungeonWeapons.cache;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KPDCUtil;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class WeaponCache {

    private final static Cache<UUID, Weapon> WEAPON_CACHE = Caffeine.newBuilder()
            .expireAfterWrite(30, TimeUnit.MINUTES)
            .build();

    public static void addWeaponToCache(Weapon weapon) {
        WEAPON_CACHE.put(weapon.getId(), weapon);
 //       KColoredLogger.info("weapon added to cache: " + weapon.getId());
    }

    public static void removeWeaponFromCache(UUID id) {
        WEAPON_CACHE.invalidate(id);
    }

    public static Weapon getWeaponFromCache(UUID id) {
        return WEAPON_CACHE.getIfPresent(id);
    }

}
