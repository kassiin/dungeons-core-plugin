package brcomkassin.dungeonWeapons.cache;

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
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    public static void addWeaponToCache(Weapon weapon) {
        WEAPON_CACHE.put(weapon.getId(), weapon);
    }

    public static void removeWeaponFromCache(UUID id) {
        WEAPON_CACHE.invalidate(id);
    }

    public static Weapon getWeaponFromCache(UUID id) {
        if (!WEAPON_CACHE.asMap().containsKey(id)) return null;
        return WEAPON_CACHE.getIfPresent(id);
    }

}
