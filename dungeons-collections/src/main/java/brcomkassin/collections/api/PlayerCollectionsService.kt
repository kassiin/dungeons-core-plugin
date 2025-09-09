package brcomkassin.collections.api

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.ICollectionConfigurationManager
import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.dao.service.CollectionProgressionDaoService
import org.bukkit.entity.Player
import java.util.UUID

class PlayerCollectionsService(
    private val daoService: CollectionProgressionDaoService,
    private val configurationManager: ICollectionConfigurationManager) : IPlayerCollectionsService {

    override suspend fun addExperience(player: Player, collectionKey: String, amount: Double): CollectionProgression {
        val progression = getOrCreateProgression(player.uniqueId, collectionKey)

        progression.experience += amount

        daoService.merge(progression)
        return progression
    }

    override suspend fun removeExperience(player: Player, collectionKey: String, amount: Double): CollectionProgression {
        val progression = getOrCreateProgression(player.uniqueId, collectionKey)

        progression.experience = (progression.experience - amount).coerceAtLeast(0.0)

        daoService.merge(progression)
        return progression
    }

    override suspend fun getExperience(player: Player, collectionKey: String): Double {
        return getProgression(player, collectionKey)?.experience ?: 0.0
    }

    override suspend fun getStage(player: Player, collectionKey: String): Int {
        val progression = getProgression(player, collectionKey) ?: return 0
        return calculateStageFor(progression)
    }

    override suspend fun getProgression(player: Player, collectionKey: String): CollectionProgression? {
        return daoService.find(player.uniqueId)?.find { it.collectionKey == collectionKey }
    }

    override suspend fun getAllProgressions(player: Player): List<CollectionProgression> {
        return daoService.find(player.uniqueId) ?: emptyList()
    }

    override suspend fun getProgressionsByCategory(player: Player, category: CollectionType): List<CollectionProgression> {
        return getAllProgressions(player).filter { it.collectionType == category }
    }

    private suspend fun getOrCreateProgression(playerUuid: UUID, collectionKey: String): CollectionProgression {
        val existingProgression = daoService.find(playerUuid)?.find { it.collectionKey == collectionKey }
        if (existingProgression != null) {
            return existingProgression
        }

        val config = configurationManager.get(collectionKey)
            ?: throw IllegalArgumentException("Collection with key '$collectionKey' not found in configuration.")

        val newProgression = CollectionProgression(
            id = "${playerUuid}_$collectionKey",
            collectionType = config.type,
            collectionKey = config.id,
            experience = 0.0,
            playerUuid = playerUuid
        )

        daoService.merge(newProgression)
        return newProgression
    }

    private fun calculateStageFor(progression: CollectionProgression): Int {
        val collectionConfig = configurationManager.get(progression.collectionKey) ?: return 0
        val currentStage = collectionConfig.stages
            .sortedByDescending { it.stage }
            .find { stageConfig -> progression.experience >= stageConfig.experienceRequired }

        return currentStage?.stage ?: 0
    }
}
