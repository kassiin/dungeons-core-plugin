package brcomkassin.collections.api

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.ICollectionConfigurationManager
import brcomkassin.collections.configuration.model.CollectionConfiguration
import brcomkassin.collections.util.BlockValidationUtil
import org.bukkit.Material
import org.bukkit.entity.EntityType

class CollectionRegistryService(
    private val configurationManager: ICollectionConfigurationManager
) : ICollectionRegistryService {

    private inner class CollectionMappingCache {

        val materialToCollections: Map<Material, List<CollectionConfiguration>> by lazy {
            buildMaterialToCollectionsMap()
        }

        val customIdToCollections: Map<String, List<CollectionConfiguration>> by lazy {
            buildCustomIdToCollectionsMap()
        }

        val entityTypeToCollection: Map<EntityType, CollectionConfiguration> by lazy {
            buildEntityTypeToCollectionMap()
        }

        val vanillaBlockTypes: Set<Material> by lazy {
            materialToCollections.keys.filter { isBlockMaterial(it) }.toSet()
        }

        val vanillaItemTypes: Set<Material> by lazy {
            materialToCollections.keys.filter { isItemMaterial(it) }.toSet()
        }

        val vanillaEntityTypes: Set<EntityType> by lazy {
            entityTypeToCollection.keys
        }

        val customBlockIds: Set<String> by lazy {
            customIdToCollections.keys.filter { isCustomBlockId(it) }.toSet()
        }

        val customItemIds: Set<String> by lazy {
            customIdToCollections.keys.filter { !isCustomBlockId(it) }.toSet()
        }

        val customEntityIds: Set<String> by lazy {
            configurationManager.getAll()
                .mapNotNull { it.settings.entityType }
                .filter { runCatching { EntityType.valueOf(it.uppercase()) }.isFailure }
                .toSet()
        }

        private fun buildMaterialToCollectionsMap(): Map<Material, List<CollectionConfiguration>> {
            return configurationManager.getAll()
                .mapNotNull { collection ->
                    getMaterialFromCollection(collection)?.let { it to collection }
                }
                .groupBy({ it.first }, { it.second })
        }

        private fun buildCustomIdToCollectionsMap(): Map<String, List<CollectionConfiguration>> {
            return configurationManager.getAll()
                .mapNotNull { collection ->
                    getCustomIdFromCollection(collection)?.let { it to collection }
                }
                .groupBy({ it.first }, { it.second })
        }

        private fun buildEntityTypeToCollectionMap(): Map<EntityType, CollectionConfiguration> {
            return configurationManager.getAll()
                .mapNotNull { collection ->
                    collection.settings.entityType?.let { entityType ->
                        runCatching { EntityType.valueOf(entityType.uppercase()) }
                            .getOrNull()?.let { type -> type to collection }
                    }
                }
                .toMap()
        }

        private fun getMaterialFromCollection(collection: CollectionConfiguration): Material? {
            return collection.settings.blockType?.let { blockType ->
                runCatching { Material.valueOf(blockType.uppercase()) }.getOrNull()
            } ?: collection.settings.itemType?.let { itemType ->
                runCatching { Material.valueOf(itemType.uppercase()) }.getOrNull()
            }
        }

        private fun getCustomIdFromCollection(collection: CollectionConfiguration): String? {
            return collection.settings.blockType?.let { blockType ->
                if (runCatching { Material.valueOf(blockType.uppercase()) }.isFailure) {
                    blockType
                } else null
            } ?: collection.settings.itemType?.let { itemType ->
                if (runCatching { Material.valueOf(itemType.uppercase()) }.isFailure) {
                    itemType
                } else null
            }
        }

        private fun isBlockMaterial(material: Material): Boolean {
            return material.isBlock
        }

        private fun isItemMaterial(material: Material): Boolean {
            return material.isItem && !material.isBlock
        }

        private fun isCustomBlockId(customId: String): Boolean {
            return customId.contains(":") && !customId.contains("item")
        }
    }

    private val cache = CollectionMappingCache()

    override fun getCollection(collectionKey: String): CollectionConfiguration? {
        return configurationManager.get(collectionKey)
    }

    override fun getCollectionsByType(type: CollectionType): Set<CollectionConfiguration> {
        return configurationManager.getAll().filter { it.type == type }.toSet()
    }

    override fun getAllCollections(): Set<CollectionConfiguration> {
        return configurationManager.getAll()
    }

    override fun getVanillaBlockTypes(): Set<Material> = cache.vanillaBlockTypes
    override fun getCustomBlockIds(): Set<String> = cache.customBlockIds
    override fun getVanillaEntityTypes(): Set<EntityType> = cache.vanillaEntityTypes
    override fun getCustomEntityIds(): Set<String> = cache.customEntityIds
    override fun getVanillaItemTypes(): Set<Material> = cache.vanillaItemTypes
    override fun getCustomItemIds(): Set<String> = cache.customItemIds

    override fun getCollectionByVanillaMaterial(material: Material): CollectionConfiguration? {
        return cache.materialToCollections[material]?.firstOrNull()
            ?: findCollectionByWoodVariation(material)
    }

    override fun getCollectionByCustomId(customId: String): CollectionConfiguration? {
        return cache.customIdToCollections[customId]?.firstOrNull()
    }

    override fun getCollectionByEntityType(entityType: EntityType): CollectionConfiguration? {
        return cache.entityTypeToCollection[entityType]
    }

    private fun findCollectionByWoodVariation(material: Material): CollectionConfiguration? {
        val baseLogMaterial = BlockValidationUtil.getBaseLogMaterial(material)
        return baseLogMaterial?.let { cache.materialToCollections[it]?.firstOrNull() }
    }

    override fun getAllCollectionsByVanillaMaterial(material: Material): List<CollectionConfiguration> {
        return cache.materialToCollections[material] ?: emptyList()
    }

    override fun getAllCollectionsByCustomId(customId: String): List<CollectionConfiguration> {
        return cache.customIdToCollections[customId] ?: emptyList()
    }
}