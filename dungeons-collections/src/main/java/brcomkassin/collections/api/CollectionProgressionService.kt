package brcomkassin.collections.api

import brcomkassin.collections.api.event.PlayerCollectionGainExperienceEvent
import brcomkassin.collections.api.event.PlayerNewCollectionStageEvent
import brcomkassin.collections.api.event.PlayerUnlockingNewCollectionEvent
import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.ICollectionConfigurationManager
import brcomkassin.collections.configuration.model.CollectionConfiguration
import brcomkassin.collections.configuration.model.CollectionStageConfiguration
import brcomkassin.collections.dao.model.CollectionProgressionModel
import brcomkassin.collections.dao.service.ICollectionProgressionDaoService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import java.util.UUID

class CollectionProgressionService(
    private val daoService: ICollectionProgressionDaoService,
    private val configurationManager: ICollectionConfigurationManager,
    private val mainThreadDispatcher: CoroutineDispatcher
) : ICollectionProgressionService {

    override suspend fun addExperience(
        player: Player,
        collectionKey: String,
        amount: Double
    ) {
        val progression = getOrCreateProgression(player, collectionKey)
        val oldStage = calculateStageFor(progression)

        progression.experience += amount
        daoService.merge(progression)

        val playerCollection = getProgression(player, collectionKey) ?: return
        val newStage = calculateStageFor(progression)

        withContext(mainThreadDispatcher) {
            val gainEvent = PlayerCollectionGainExperienceEvent(player, playerCollection, amount)
            Bukkit.getPluginManager().callEvent(gainEvent)

            if (newStage > oldStage) {
                val stageEvent = PlayerNewCollectionStageEvent(player, playerCollection)
                Bukkit.getPluginManager().callEvent(stageEvent)
            }
        }
    }

    override suspend fun removeExperience(player: Player, collectionReference: String, amount: Double) {
        val progression = getOrCreateProgression(player, collectionReference)
        progression.experience = (progression.experience - amount).coerceAtLeast(0.0)
        daoService.merge(progression)
    }

    override suspend fun getExperience(player: Player, collectionReference: String): Double {
        return getProgression(player, collectionReference)?.experience ?: 0.0
    }

    override suspend fun getStage(player: Player, collectionReference: String): Int {
        return getProgression(player, collectionReference)?.stage ?: 0
    }

    override suspend fun getProgression(player: Player, collectionReference: String): CollectionProgression? {
        val collectionProgression =
            daoService.find(player.uniqueId.toString()).find { it.collectionReference.equals(collectionReference, true) }
                ?: return null

        val collectionConfiguration = getCollectionConfigurationOrPrune(collectionReference) ?: return null

        return CollectionProgression(
            collectionConfiguration,
            calculateStageFor(collectionProgression),
            collectionProgression.experience
        )
    }

    override suspend fun getAllProgressions(player: Player): List<CollectionProgression> {
        val collectionProgressions = daoService.find(player.uniqueId.toString())
        val playerProgressions = mutableListOf<CollectionProgression>()
        for (collectionProgression in collectionProgressions) {
            val collectionConfiguration =
                getCollectionConfigurationOrPrune(collectionProgression.collectionReference) ?: continue
            playerProgressions.add(
                CollectionProgression(
                    collectionConfiguration,
                    calculateStageFor(collectionProgression),
                    collectionProgression.experience
                )
            )
        }

        return playerProgressions
    }

    override suspend fun getProgressionsByCategory(
        player: Player,
        category: CollectionType
    ): List<CollectionProgression> {
        return getAllProgressions(player).filter { it.collectionConfiguration.type == category }
    }

    override suspend fun getExperienceForNextStage(player: Player, collectionReference: String): Double {
        val collectionProgression =
            daoService.find(player.uniqueId.toString()).find { it.collectionReference == collectionReference }
                ?: return 0.0

        val nextStageConfig = getNextStageConfig(collectionProgression)

        return nextStageConfig?.experienceRequired ?: 0.0
    }

    override suspend fun getExperienceRemainingForNextStage(player: Player, collectionReference: String): Double {
        val progression = getProgression(player, collectionReference) ?: return 0.0
        val nextStageXp = getExperienceForNextStage(player, collectionReference)

        if (nextStageXp <= 0) return 0.0

        return (nextStageXp - progression.experience).coerceAtLeast(0.0)
    }

    private suspend fun getOrCreateProgression(
        player: Player,
        collectionReference: String
    ): CollectionProgressionModel {
        val existingProgression =
            daoService.find(player.uniqueId.toString()).find { it.collectionReference.equals(collectionReference, ignoreCase = true) }

        if (existingProgression != null)
            return existingProgression

        val config = configurationManager.get(collectionReference)
            ?: throw IllegalArgumentException("Collection with key '$collectionReference' not found in configuration.")

        val newProgression = CollectionProgressionModel(
            id = UUID.randomUUID().toString(),
            collectionType = config.type.name,
            collectionReference = config.id,
            experience = 0.0,
            playerId = player.uniqueId.toString()
        )

        withContext(mainThreadDispatcher) {
            val event = PlayerUnlockingNewCollectionEvent(player, config)
            Bukkit.getPluginManager().callEvent(event)
        }

        daoService.merge(newProgression)
        return newProgression
    }

    private fun calculateStageFor(progression: CollectionProgressionModel): Int {
        val collectionConfig = configurationManager.get(progression.collectionReference) ?: return 0
        return collectionConfig.stages.count { progression.experience >= it.experienceRequired }
    }



    private fun getNextStageConfig(progression: CollectionProgressionModel): CollectionStageConfiguration? {
        val currentStage = calculateStageFor(progression)
        val collectionConfig = configurationManager.get(progression.collectionReference) ?: return null
        return collectionConfig.stages.find { it.stage == currentStage + 1 }
    }

    private suspend fun getCollectionConfigurationOrPrune(collectionReference: String): CollectionConfiguration? {
        return configurationManager.get(collectionReference) ?: run {
            daoService.deleteByCollectionReference(collectionReference)
            null
        }
    }
}