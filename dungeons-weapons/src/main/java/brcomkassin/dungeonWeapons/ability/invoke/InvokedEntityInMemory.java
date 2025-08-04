package brcomkassin.dungeonWeapons.ability.invoke;

import java.util.*;

public class InvokedEntityInMemory {

    private static final Map<UUID, List<UUID>> invokedEntities = new HashMap<>();

    public static void addInvokedEntity(UUID uuid, UUID entity) {
        invokedEntities.computeIfAbsent(uuid, k -> new ArrayList<>()).add(entity);
    }

    public static void removeInvokedEntity(UUID uuid, UUID entity) {
        invokedEntities.getOrDefault(uuid, null).remove(entity);
    }

    public static void clearInvokedEntities(UUID uuid) {
        invokedEntities.remove(uuid);
    }

    public static List<UUID> getInvokedEntities(UUID uuid) {
        return invokedEntities.getOrDefault(uuid, null);
    }

}
