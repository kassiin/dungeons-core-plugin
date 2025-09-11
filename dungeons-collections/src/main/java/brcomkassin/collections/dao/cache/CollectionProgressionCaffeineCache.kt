package brcomkassin.collections.dao.cache

import brcomkassin.collections.dao.model.CollectionProgressionModel
import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import java.time.Duration

class CollectionProgressionCaffeineCache : ICollectionProgressionCache {

    private companion object {
        val EXPIRATION_DURATION: Duration = Duration.ofMinutes(15)
    }

    private val cache: Cache<String, MutableList<CollectionProgressionModel>> = Caffeine.newBuilder()
        .expireAfterAccess(EXPIRATION_DURATION)
        .maximumSize(1000)
        .build()

    override fun put(collectionProgressionModel: CollectionProgressionModel?) {
        if (collectionProgressionModel == null) return

        val progressionsForPlayer = cache.get(collectionProgressionModel.playerId) {
            mutableListOf()
        }

        val updatedProgressions = progressionsForPlayer.toMutableList().apply {
            removeIf {
                it.playerId == collectionProgressionModel.playerId &&
                        it.collectionReference == collectionProgressionModel.collectionReference
            }
            add(collectionProgressionModel)
        }

        cache.put(collectionProgressionModel.playerId, updatedProgressions)
    }

    override fun find(playerId: String): List<CollectionProgressionModel>? {
        return cache.getIfPresent(playerId)
    }

    override fun remove(playerId: String) {
        cache.invalidate(playerId)
    }
}