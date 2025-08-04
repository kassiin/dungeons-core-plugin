package brcomkassin.dungeonWeapons;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DamageIgnoreController {

    private static final Map<UUID, Long> ignoredEntities = new ConcurrentHashMap<>();

    public static void markToIgnoreNextDamage(UUID entityUUID, long durationMillis) {
        long expiration = System.currentTimeMillis() + durationMillis;
        ignoredEntities.put(entityUUID, expiration);
    }

    public static boolean shouldIgnore(UUID entityUUID) {
        Long expiration = ignoredEntities.get(entityUUID);

        if (expiration == null) return false;

        if (System.currentTimeMillis() > expiration) {
            ignoredEntities.remove(entityUUID);
            return false;
        }

        ignoredEntities.remove(entityUUID);
        return true;
    }

    public static void cleanupExpired() {
        long now = System.currentTimeMillis();
        ignoredEntities.entrySet().removeIf(entry -> entry.getValue() < now);
    }
}
