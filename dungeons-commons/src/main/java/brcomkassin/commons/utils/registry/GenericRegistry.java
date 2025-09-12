package brcomkassin.commons.utils.registry;

import java.util.Collection;

public interface GenericRegistry<K, V> {
    void register(K k  ,V value);

    void unregister(K key);

    V get(K key);

    Collection<K> getAllKeys();

    Collection<V> getAllValues();

    void clear();
}
