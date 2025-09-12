package brcomkassin.dungeonsForge.forge.repository;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsForge.forge.Forge;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.util.Collection;

public class CachedForgeRepository implements GenericRegistry<String, Forge> {

    private final Cache<String, Forge> CACHE = Caffeine.newBuilder().build();

    @Override
    public void register(String s, Forge value) {
        CACHE.put(s, value);
    }

    @Override
    public void unregister(String key) {
        CACHE.invalidate(key);
    }

    @Override
    public Forge get(String key) {
        return CACHE.getIfPresent(key);
    }

    @Override
    public Collection<String> getAllKeys() {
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
