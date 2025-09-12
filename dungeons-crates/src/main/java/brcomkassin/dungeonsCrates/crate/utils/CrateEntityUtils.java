package brcomkassin.dungeonsCrates.crate.utils;

import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.Crate;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

public final class CrateEntityUtils {

    private CrateEntityUtils() {
    }

    public static boolean isCrateEntity(Entity entity, Crate crate) {
        if (entity == null || crate == null) return false;

        PersistentDataContainer container = entity.getPersistentDataContainer();
        return container.has(
                new NamespacedKey(DungeonsCratesModule.getPlugin(), crate.getId()),
                PersistentDataType.STRING
        );
    }

    public static UUID getCrateUUID(Entity entity) {
        if (entity == null) return null;
        PersistentDataContainer container = entity.getPersistentDataContainer();
        String id = container.get(new NamespacedKey(DungeonsCratesModule.getPlugin(), "entity_id"), PersistentDataType.STRING);

        if (id == null) return null;

        return UUID.fromString(id);
    }

}
