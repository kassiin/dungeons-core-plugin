package brcomkassin.dungeonsCrates.crate.utils;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@NoArgsConstructor(access = AccessLevel.PRIVATE)

public class CrateSecurity {

    private static final Cache<UUID, Boolean> OPENED_CRATES = Caffeine.newBuilder()
            .expireAfterWrite(7, TimeUnit.MINUTES)
            .build();

    public static boolean isAlreadyOpened(UUID entityId) {
        return OPENED_CRATES.getIfPresent(entityId) != null;
    }

    public static void markOpened(UUID entityId) {
        OPENED_CRATES.put(entityId, Boolean.TRUE);
    }

}