package brcomkassin.dungeonsForge.forge.utils;

import brcomkassin.dungeonsForge.DungeonsForgeModule;
import brcomkassin.dungeonsForge.forge.Forge;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class ForgeEntityUtils {

    public static boolean isForge(Entity entity) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        return pdc.has(new NamespacedKey(DungeonsForgeModule.getPlugin(), "forge-entity"));
    }

    public static void setForgePDC(Entity entity, Forge forge) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        pdc.set(new NamespacedKey(DungeonsForgeModule.getPlugin(), "forge-entity"),
                PersistentDataType.STRING, forge.getName());
    }

    public static String getForgePDC(Entity entity) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        return pdc.get(new NamespacedKey(DungeonsForgeModule.getPlugin(), "forge-entity"),
                PersistentDataType.STRING);
    }

}
