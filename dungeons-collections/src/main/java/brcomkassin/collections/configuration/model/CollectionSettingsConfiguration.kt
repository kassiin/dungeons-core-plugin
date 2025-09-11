package brcomkassin.collections.configuration.model

import org.bukkit.inventory.ItemStack

data class CollectionSettingsConfiguration(
    val displayName: String,
    val icon: ItemStack,
    val blockType: String?,
    val entityType: String?,
    val itemType: String?
)