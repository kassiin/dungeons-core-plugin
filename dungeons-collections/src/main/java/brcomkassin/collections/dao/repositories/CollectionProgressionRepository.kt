package brcomkassin.collections.dao.repositories

import brcomkassin.collections.dao.cache.ICollectionProgressionCache
import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.dao.model.CollectionProgressions
import brcomkassin.collections.database.IDatabaseExecutor
import java.util.UUID

class CollectionProgressionRepository(val databaseExecutor: IDatabaseExecutor) : ICollectionProgressionCache {

    private companion object {
        const val TABLE_NAME = "dungeons-playerProgression-collections"
    }

    fun setup() {
        databaseExecutor.executeWrite("CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`id` VARCHAR(36) PRIMARY KEY, `type` VARCHAR(32) NOT NULL, `experience` VARCHAR(32) NOT NULL, `player_progression_id` VARCHAR(36) REFERENCES `dungeons_player_progressions`(`id``) NOT NULL)")
    }

    override suspend fun put(collectionProgression: CollectionProgression?) {
        databaseExecutor
            .executeWriteAsync("INSERT INTO `${TABLE_NAME}` (`id`, `type`, `experience`, `player_id`) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE `experience` = VALUES(?)") {
                it.setString(1, collectionProgression?.id)
                it.setString(2, collectionProgression?.type)
                it.setDouble(3, collectionProgression?.experience ?: 0.0)
                it.setString(4, collectionProgression?.playerUuid.toString())
                it.setDouble(5, collectionProgression?.experience ?: 0.0)
            }
    }

    override suspend fun find(playerUuid: UUID): CollectionProgressions? {
        return databaseExecutor
            .executeReadAsync("SELECT * FROM `${TABLE_NAME}` WHERE `player_id` = ?", CollectionProgressionsAdapter) {
                it.setString(1, playerUuid.toString())
            }
    }

    override suspend fun remove(playerUuid: UUID) {
        databaseExecutor
            .executeWriteAsync("DELETE FROM `${TABLE_NAME}` WHERE `player_id` = ?") {
                it.setString(1, playerUuid.toString())
            }
    }
}
