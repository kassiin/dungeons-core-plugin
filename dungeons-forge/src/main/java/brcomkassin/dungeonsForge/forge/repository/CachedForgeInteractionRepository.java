package brcomkassin.dungeonsForge.forge.repository;

import brcomkassin.commons.utils.registry.GenericOptionalRegistry;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class CachedForgeInteractionRepository implements GenericOptionalRegistry<String, String> {

    private final Cache<String, String> CACHE = Caffeine.newBuilder()
            .expireAfterAccess(3, TimeUnit.MINUTES)
            .build();

    @Override
    public void register(String s, String value) {
        CACHE.put(s, value);
    }

    @Override
    public void unregister(String key) {
        CACHE.invalidate(key);
    }

    @Override
    public Optional<String> get(String key) {
        return Optional.of(CACHE.getIfPresent(key));
    }

    @Override
    public Optional<Collection<String>> getAllKeys() {
        return Optional.of(CACHE.asMap().keySet());
    }

    @Override
    public Optional<Collection<String>> getAllValues() {
        return Optional.of(CACHE.asMap().values());
    }

    @Override
    public void clear() {
        CACHE.invalidateAll();
    }

}
