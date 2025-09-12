package brcomkassin.dungeonsCrates.crate.cache;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.crate.key.KeyItem;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;

public class KeyRegistry implements GenericRegistry<String, KeyItem> {

    private final Cache<String, KeyItem> keys = Caffeine.newBuilder().build();

    @Override
    public void register(String s, KeyItem value) {
        keys.put(s, value);
    }

    @Override
    public void unregister(String key) {
        keys.invalidate(key);
    }

    @Override
    public KeyItem get(String key) {
        return keys.getIfPresent(key);
    }

    @Override
    public Collection<String> getAllKeys() {
        return keys.asMap().keySet();
    }

    @Override
    public Collection<KeyItem> getAllValues() {
        return keys.asMap().values();
    }

    @Override
    public void clear() {
        keys.cleanUp();
    }
}
