package brcomkassin.dungeonsForge.forge.service;

import brcomkassin.commons.utils.registry.GenericOptionalRegistry;
import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsForge.forge.Forge;
import lombok.Data;
import org.bukkit.Location;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

@Data
public class ForgeService {

    private final GenericRegistry<String, Forge> forgeRegistry;
    private final GenericRegistry<Location, Forge> forgeLocationRegistry;
    private final GenericRegistry<Location, Forge> forgeReferencePointRegistry;
    private final GenericRegistry<Location, UUID> forgetPointLockerRegistry;
    private final GenericOptionalRegistry<String, String> forgeInteractionRegistry;


    public void createForge(Forge forge) {
        if (forge == null) return;
        forgeRegistry.register(forge.getName(), forge);
        forgeLocationRegistry.register(forge.getLocation(), forge);
        forge.getPoints().forEach((idx, loc) -> forgeReferencePointRegistry.register(loc, forge));
    }

    public void removeForge(Forge forge) {
        if (forge == null) return;
        forgeRegistry.unregister(forge.getName());
        forgeLocationRegistry.unregister(forge.getLocation());
        forge.getPoints().values().forEach(forgeReferencePointRegistry::unregister);
        forge.getPoints().values().forEach(forgetPointLockerRegistry::unregister);
    }

    public Optional<Forge> getForgeByName(String name) {
        return Optional.ofNullable(forgeRegistry.get(name));
    }

    public Optional<Forge> getForgeByLocation(Location location) {
        return Optional.ofNullable(forgeLocationRegistry.get(location));
    }

    public Optional<Forge> getForgeByReferencePoint(Location location) {
        return Optional.ofNullable(forgeReferencePointRegistry.get(location));
    }

    public boolean blockIsInAForge(Location location) {
        return forgeLocationRegistry.get(location) != null;
    }

    public boolean addReferencePoint(Forge forge, Location point) {
        if (forge.getPoints().size() == 4) return false;
        forge.setPoint(forge.getPoints().size() + 1, point);
        forgeReferencePointRegistry.register(point, forge);
        return true;
    }

    public void removeReferencePoint(Forge forge, int index) {
        forgeReferencePointRegistry.unregister(forge.getPoint(index).get());
        forgetPointLockerRegistry.unregister(forge.getPoint(index).get());
        forge.removePoint(index);
    }

    public void removeReferencePoint(Forge forge, Location location) {
        forgeReferencePointRegistry.unregister(forge.getPoint(location).get());
        forgetPointLockerRegistry.unregister(location);
        forge.removePoint(location);
    }

    public boolean hasAForgeInThisLocation(Location location) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Location checkLoc = location.clone().add(x, 0, z);
                if (getForgeByLocation(checkLoc).isPresent()) return true;
            }
        }
        return false;
    }

    public Collection<Forge> getAllForges() {
        return forgeRegistry.getAllValues();
    }
}