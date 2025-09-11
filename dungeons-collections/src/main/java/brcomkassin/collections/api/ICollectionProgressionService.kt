package brcomkassin.collections.api

import brcomkassin.collections.common.CollectionType
import org.bukkit.Material
import org.bukkit.entity.Player

interface ICollectionProgressionService {

    suspend fun addExperience(player: Player, collectionKey: String, amount: Double)

    suspend fun addExperience(player: Player, material: Material, amount: Double) =
        addExperience(player, material.name, amount)

    suspend fun removeExperience(player: Player, collectionReference: String, amount: Double)

    suspend fun getExperience(player: Player, collectionReference: String): Double

    suspend fun getStage(player: Player, collectionReference: String): Int

    suspend fun getStage(player: Player, material: Material): Int {
        val key = material.name.lowercase()
        return getStage(player, key)
    }

    suspend fun getProgression(player: Player, collectionReference: String): CollectionProgression?

    suspend fun getAllProgressions(player: Player): List<CollectionProgression>

    suspend fun getProgressionsByCategory(player: Player, category: CollectionType): List<CollectionProgression>

    suspend fun getExperienceForNextStage(player: Player, collectionReference: String): Double?

    suspend fun getExperienceRemainingForNextStage(player: Player, collectionReference: String): Double?

    suspend fun hasCollectionProgression(player: Player, collectionReference: String) =
        getProgression(player, collectionReference) != null

}
