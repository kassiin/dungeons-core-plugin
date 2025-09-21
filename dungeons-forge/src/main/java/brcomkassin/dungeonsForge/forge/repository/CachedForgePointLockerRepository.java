package brcomkassin.dungeonsForge.forge.repository;

import brcomkassin.commons.utils.registry.GenericRegistry;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.bukkit.Location;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class CachedForgePointLockerRepository implements GenericRegistry<Location, UUID> {

    private final Cache<Location, UUID> cache = Caffeine.newBuilder()
            .expireAfterWrite(4, TimeUnit.MINUTES)
            .build();

    @Override
    public void register(Location location, UUID value) {
        cache.put(location, value);
    }

    @Override
    public void unregister(Location key) {
        cache.invalidate(key);
    }

    @Override
    public UUID get(Location key) {
        return cache.getIfPresent(key);
    }

    @Override
    public Collection<Location> getAllKeys() {
        return cache.asMap().keySet();
    }

    @Override
    public Collection<UUID> getAllValues() {
        return cache.asMap().values();
    }

    @Override
    public void clear() {
        cache.invalidateAll();
    }
}
