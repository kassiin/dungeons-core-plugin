package brcomkassin.collections.dao.repositories

import brcomkassin.collections.dao.model.CollectionProgressionModel
import brcomkassin.collections.database.IDatabaseExecutor

class CollectionProgressionRepository(private val databaseExecutor: IDatabaseExecutor) : ICollectionProgressionRepository {

    private companion object {
        const val TABLE_NAME = "collection_progressions"
    }

    override fun setup() {
        val sql = """
            CREATE TABLE IF NOT EXISTS `$TABLE_NAME` (
                `id` VARCHAR(36) PRIMARY KEY,
                `collection_type` VARCHAR(32) NOT NULL,
                `collection_reference` VARCHAR(64) NOT NULL,
                `experience` DOUBLE NOT NULL DEFAULT 0.0,
                `player_id` VARCHAR(36) NOT NULL,
                INDEX `idx_player_id` (`player_id`)
            )
        """.trimIndent()
        databaseExecutor.executeWrite(sql, null)
    }

    override suspend fun save(collectionProgressionModel: CollectionProgressionModel) {
        val sql = """
            INSERT INTO `$TABLE_NAME` (id, player_id, collection_reference, collection_type, experience) 
            VALUES (?, ?, ?, ?, ?) 
            ON DUPLICATE KEY UPDATE experience = VALUES(experience)
        """.trimIndent()

        databaseExecutor.executeWrite(sql) {
            it.setString(1, collectionProgressionModel.id)
            it.setString(2, collectionProgressionModel.playerId)
            it.setString(3, collectionProgressionModel.collectionReference)
            it.setString(4, collectionProgressionModel.collectionType)
            it.setDouble(5, collectionProgressionModel.experience)
        }
    }

    override suspend fun find(playerId: String): List<CollectionProgressionModel> {
        val sql = "SELECT * FROM `$TABLE_NAME` WHERE `player_id` = ?"
        return databaseExecutor.executeRead(sql, CollectionProgressionsSqlAdapter) {
            it.setString(1, playerId)
        }
    }

    override suspend fun deleteByPlayerId(playerId: String) {
        val sql = "DELETE FROM `$TABLE_NAME` WHERE `player_id` = ?"
        databaseExecutor.executeWrite(sql) {
            it.setString(1, playerId)
        }
    }

    override suspend fun deleteByCollectionReference(collectionReference: String) {
        val sql = "DELETE FROM `$TABLE_NAME` WHERE `collection_reference` = ?"
        databaseExecutor.executeWrite(sql) {
            it.setString(1, collectionReference)
        }
    }
}