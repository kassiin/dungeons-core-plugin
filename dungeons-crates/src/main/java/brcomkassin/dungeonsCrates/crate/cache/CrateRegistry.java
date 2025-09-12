package brcomkassin.dungeonsCrates.crate.cache;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.crate.Crate;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;
import java.util.Collections;

public class CrateRegistry implements GenericRegistry<String, Crate> {

    private final Cache<String, Crate> crates = Caffeine.newBuilder().build();

    @Override
    public void register(String id,Crate crate) {
        crates.put(id, crate);
    }

    @Override
    public void unregister(String id) {
        crates.invalidate(id);
    }

    @Override
    public Crate get(String id) {
        return crates.getIfPresent(id);
    }

    @Override
    public Collection<String> getAllKeys() {
        return Collections.unmodifiableSet(crates.asMap().keySet());
    }

    @Override
    public Collection<Crate> getAllValues() {
        return Collections.unmodifiableCollection(crates.asMap().values());
    }

    @Override
    public void clear() {
        crates.invalidateAll();
    }
}

