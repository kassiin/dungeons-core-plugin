package brcomkassin.dungeonsVisualEffectsLib.modelengine.cache;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArraySet;

public class ModelEngineEntityCache {
    private static final Set<UUID> IMMUNE_ENTITIES = new CopyOnWriteArraySet<>();

    public static void register(UUID entityId) {
        IMMUNE_ENTITIES.add(entityId);
    }

    public static void unregister(UUID entityId) {
        IMMUNE_ENTITIES.remove(entityId);
    }

    public static boolean isImmune(UUID entityId) {
        return IMMUNE_ENTITIES.contains(entityId);
    }
}

