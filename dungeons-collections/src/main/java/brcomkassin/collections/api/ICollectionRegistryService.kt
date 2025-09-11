package brcomkassin.collections.api

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.model.CollectionConfiguration
import org.bukkit.Material
import org.bukkit.entity.EntityType

interface ICollectionRegistryService {

    fun getCollection(collectionKey: String): CollectionConfiguration?
    fun getCollectionsByType(type: CollectionType): Set<CollectionConfiguration>
    fun getAllCollections(): Set<CollectionConfiguration>

    fun getVanillaBlockTypes(): Set<Material>
    fun getCustomBlockIds(): Set<String>

    fun getVanillaEntityTypes(): Set<EntityType>
    fun getCustomEntityIds(): Set<String>

    fun getVanillaItemTypes(): Set<Material>
    fun getCustomItemIds(): Set<String>

    fun getCollectionByVanillaMaterial(material: Material): CollectionConfiguration?
    fun getCollectionByCustomId(customId: String): CollectionConfiguration?
    fun getCollectionByEntityType(entityType: EntityType): CollectionConfiguration?

    fun getAllCollectionsByVanillaMaterial(material: Material): List<CollectionConfiguration> {
        val collection = getCollectionByVanillaMaterial(material)
        return if (collection != null) listOf(collection) else emptyList()
    }

    fun getAllCollectionsByCustomId(customId: String): List<CollectionConfiguration> {
        val collection = getCollectionByCustomId(customId)
        return if (collection != null) listOf(collection) else emptyList()
    }
}