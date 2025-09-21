package brcomkassin.dungeonsForge.forge.repository;

import brcomkassin.dungeonsForge.forge.usesession.ForgeCraftSession;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class PlayerForgeSessionRegistry {

    private static final Map<UUID, ForgeCraftSession> sessions = new HashMap<>();

    public static Optional<ForgeCraftSession> getSession(UUID playerId) {
        return Optional.ofNullable(sessions.get(playerId));
    }

    public static void registerSession(UUID playerId, ForgeCraftSession session) {
        sessions.put(playerId, session);
    }

    public static void removeSession(UUID playerId) {
        sessions.remove(playerId);
    }

    public static void clearAll() {
        sessions.clear();
    }

}
