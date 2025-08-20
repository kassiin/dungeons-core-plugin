package brcomkassin.dungeonWeapons.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

public class PlayerAbilityInUseCache {

    private static final Cache<String, Set<String>> playerAbilityInUseCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(5))
            .build();

    public static void add(String abilityName, String playerName) {
        playerAbilityInUseCache.asMap().compute(abilityName, (k, set) -> {
            if (set == null) set = ConcurrentHashMap.newKeySet();
            set.add(playerName);
            return set;
        });
    }

    public static void remove(String abilityName, String playerName) {
        playerAbilityInUseCache.asMap().computeIfPresent(abilityName, (k, set) -> {
            set.remove(playerName);
            return set.isEmpty() ? null : set;
        });
    }

    public static boolean contains(String abilityName, String playerName) {
        Set<String> set = playerAbilityInUseCache.getIfPresent(abilityName);
        return set != null && set.contains(playerName);
    }

    public static Set<String> get(String abilityName) {
        return playerAbilityInUseCache.getIfPresent(abilityName);
    }
}
