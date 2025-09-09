package brcomkassin.collections.dao.cache

import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.dao.model.CollectionProgressions
import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import java.time.Duration
import java.util.UUID

class CollectionProgressionCaffeineCache : ICollectionProgressionCache {

    private companion object {
        val EXPIRATION_DURATION: Duration = Duration.ofMinutes(15)
    }

    private val cache: Cache<UUID, CollectionProgressions> = Caffeine.newBuilder()
        .expireAfterAccess(EXPIRATION_DURATION)
        .maximumSize(1000)
        .build()

    override suspend fun put(collectionProgression: CollectionProgression?) {
        if (collectionProgression == null) return

        val progressionsForPlayer = cache.get(collectionProgression.playerUuid) {
            mutableListOf()
        }

        val updatedProgressions = progressionsForPlayer.toMutableList().apply {
            removeIf { it.id == collectionProgression.id }
            add(collectionProgression)
        }

        cache.put(collectionProgression.playerUuid, updatedProgressions)
    }

    override suspend fun find(playerUuid: UUID): CollectionProgressions? {
        return cache.getIfPresent(playerUuid)
    }

    override suspend fun remove(playerUuid: UUID) {
        cache.invalidate(playerUuid)
    }
}
