package brcomkassin.dungeonsForge.forge.repository;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsForge.forge.Forge;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.bukkit.Location;

import java.util.Collection;

public class CachedForgeLocationRepository implements GenericRegistry<Location, Forge> {

    private final Cache<Location, Forge> CACHE = Caffeine.newBuilder().build();

    @Override
    public void register(Location location, Forge value) {
        CACHE.put(location, value);
    }

    @Override
    public void unregister(Location  key) {
        CACHE.invalidate(key);
    }

    @Override
    public Forge get(Location key) {
        return CACHE.getIfPresent(key);
    }

    @Override
    public Collection<Location> getAllKeys() {
        return CACHE.asMap().keySet();
    }

    @Override
    public Collection<Forge> getAllValues() {
        return CACHE.asMap().values();
    }

    @Override
    public void clear() {
        CACHE.invalidateAll();
    }

}
