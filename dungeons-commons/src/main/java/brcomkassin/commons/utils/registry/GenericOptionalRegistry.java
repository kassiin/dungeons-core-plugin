package brcomkassin.commons.utils.registry;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class GenericOptionalRegistry<K, V> {

    private final Cache<K, V> cache = Caffeine.newBuilder().build();

    public void register(K k, V value) {
        cache.put(k, value);
    }

    public void unregister(K key) {
        cache.invalidate(key);
    }

    public Optional<V> get(K key) {
        return Optional.ofNullable(cache.getIfPresent(key));
    }

    public Set<K> getAllKeys() {
        return cache.asMap().keySet().stream()
                .collect(Collectors.toUnmodifiableSet());
    }

    public Collection<V> getAllValues() {
        return cache.asMap().values().stream()
                .toList();
    }

    public void clear() {
        cache.invalidateAll();
    }

}
