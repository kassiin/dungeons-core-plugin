package brcomkassin.dungeonWeapons.cooldown;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class CaffeineCooldownService implements CooldownService {

    private static final CaffeineCooldownService INSTANCE = new CaffeineCooldownService();

    private final Cache<CooldownKey, Long> cooldownCache;

    private CaffeineCooldownService() {
        this.cooldownCache = Caffeine.newBuilder()
                .expireAfterAccess(5, TimeUnit.MINUTES)
                .build();
    }

    public static CaffeineCooldownService getInstance() {
        return INSTANCE;
    }

    @Override
    public void setCooldown(CooldownKey key, Duration duration) {
        long expirationTimestamp = System.currentTimeMillis() + duration.toMillis();
        cooldownCache.put(key, expirationTimestamp);
    }

    @Override
    public boolean isOnCooldown(CooldownKey key) {
        Long expirationTimestamp = cooldownCache.getIfPresent(key);
        if (expirationTimestamp == null) return false;
        return System.currentTimeMillis() < expirationTimestamp;
    }

    @Override
    public Optional<Duration> getRemainingCooldown(CooldownKey key) {
        Long expirationTimestamp = cooldownCache.getIfPresent(key);
        if (expirationTimestamp == null) {
            return Optional.empty();
        }

        long remainingMillis = expirationTimestamp - System.currentTimeMillis();

        if (remainingMillis <= 0) {
            cooldownCache.invalidate(key);
            return Optional.empty();
        }

        return Optional.of(Duration.ofMillis(remainingMillis));
    }
}