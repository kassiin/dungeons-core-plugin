package brcomkassin.commons.utils.registry;

import java.util.Collection;
import java.util.Optional;

public interface GenericOptionalRegistry<K, V> {
    void register(K k, V value);

    void unregister(K key);

    Optional<V> get(K key);

    Optional<Collection<K>> getAllKeys();

    Optional<Collection<V>> getAllValues();

    void clear();
}
