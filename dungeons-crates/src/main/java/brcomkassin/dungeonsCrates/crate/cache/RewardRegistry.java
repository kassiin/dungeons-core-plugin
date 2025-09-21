package brcomkassin.dungeonsCrates.crate.cache;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;

public class RewardRegistry implements GenericRegistry<String, Reward> {

    private final Cache<String, Reward> rewards = Caffeine.newBuilder().build();

    @Override
    public void register(String id, Reward value) {
        rewards.put(id, value);
    }

    @Override
    public void unregister(String key) {
        rewards.invalidate(key);
    }

    @Override
    public Reward get(String id) {
        return rewards.getIfPresent(id);
    }

    @Override
    public Collection<String> getAllKeys() {
        return rewards.asMap().keySet();
    }

    @Override
    public Collection<Reward> getAllValues() {
        return rewards.asMap().values();
    }

    @Override
    public void clear() {
        rewards.cleanUp();
    }

}
