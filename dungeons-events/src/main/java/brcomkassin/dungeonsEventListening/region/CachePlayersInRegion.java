package brcomkassin.dungeonsEventListening.region;

import java.util.*;

public class CachePlayersInRegion {
    private static final Map<UUID, List<String>> playerRegions = new HashMap<>();

    public static List<String> getPlayerRegions(UUID playerId) {
        return playerRegions.getOrDefault(playerId, new ArrayList<>());
    }

    public static void setPlayerRegions(UUID playerId, List<String> regions) {
        if (regions.isEmpty()) {
            playerRegions.remove(playerId);
        } else {
            playerRegions.put(playerId, regions);
        }
    }

    public static void removePlayer(UUID playerId) {
        playerRegions.remove(playerId);
    }
}