package brcomkassin.dungeonsForge.forge.usesession;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ForgeUseCooldownRegistry {

    private static final Map<UUID, Long> cooldowns = new HashMap<>();
    private static final long COOLDOWN_MILLIS = 10_000;

    public static boolean isOnCooldown(UUID playerId) {
        return cooldowns.containsKey(playerId) && cooldowns.get(playerId) > System.currentTimeMillis();
    }

    public static void setCooldown(UUID playerId) {
        cooldowns.put(playerId, System.currentTimeMillis() + COOLDOWN_MILLIS);
    }

}
