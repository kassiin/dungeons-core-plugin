package brcomkassin.collections.util

import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.data.Ageable

object BlockValidationUtil {

    private val treeLogMaterials = setOf(
        Material.OAK_LOG, Material.BIRCH_LOG, Material.SPRUCE_LOG,
        Material.JUNGLE_LOG, Material.ACACIA_LOG, Material.DARK_OAK_LOG,
        Material.MANGROVE_LOG, Material.CHERRY_LOG, Material.CRIMSON_STEM,
        Material.WARPED_STEM
    )

    private val strippedLogMaterials = setOf(
        Material.STRIPPED_OAK_LOG, Material.STRIPPED_BIRCH_LOG, Material.STRIPPED_SPRUCE_LOG,
        Material.STRIPPED_JUNGLE_LOG, Material.STRIPPED_ACACIA_LOG, Material.STRIPPED_DARK_OAK_LOG,
        Material.STRIPPED_MANGROVE_LOG, Material.STRIPPED_CHERRY_LOG, Material.STRIPPED_CRIMSON_STEM,
        Material.STRIPPED_WARPED_STEM
    )

    private val woodMaterials = setOf(
        Material.OAK_WOOD, Material.BIRCH_WOOD, Material.SPRUCE_WOOD,
        Material.JUNGLE_WOOD, Material.ACACIA_WOOD, Material.DARK_OAK_WOOD,
        Material.MANGROVE_WOOD, Material.CHERRY_WOOD, Material.CRIMSON_HYPHAE,
        Material.WARPED_HYPHAE, Material.STRIPPED_OAK_WOOD, Material.STRIPPED_BIRCH_WOOD,
        Material.STRIPPED_SPRUCE_WOOD, Material.STRIPPED_JUNGLE_WOOD, Material.STRIPPED_ACACIA_WOOD,
        Material.STRIPPED_DARK_OAK_WOOD, Material.STRIPPED_MANGROVE_WOOD, Material.STRIPPED_CHERRY_WOOD,
        Material.STRIPPED_CRIMSON_HYPHAE, Material.STRIPPED_WARPED_HYPHAE
    )

    private val cropMaterials = setOf(
        Material.WHEAT, Material.CARROTS, Material.POTATOES, Material.BEETROOTS,
        Material.NETHER_WART, Material.COCOA, Material.SWEET_BERRY_BUSH
    )

    fun isValidBlock(material: Material, block: Block): Boolean {
        return when {
            material in cropMaterials -> isCropFullyGrown(block)
            material in getAllWoodMaterials() -> true
            else -> true // Para minérios, pedra, etc.
        }
    }

    fun isCropFullyGrown(block: Block): Boolean {
        val ageable = block.blockData as? Ageable ?: return true
        return ageable.age == ageable.maximumAge
    }

    fun isWoodMaterial(material: Material): Boolean {
        return material in getAllWoodMaterials()
    }

    fun getBaseLogMaterial(material: Material): Material? {
        return when (material) {
            Material.STRIPPED_OAK_LOG, Material.OAK_WOOD, Material.STRIPPED_OAK_WOOD -> Material.OAK_LOG
            Material.STRIPPED_BIRCH_LOG, Material.BIRCH_WOOD, Material.STRIPPED_BIRCH_WOOD -> Material.BIRCH_LOG
            Material.STRIPPED_SPRUCE_LOG, Material.SPRUCE_WOOD, Material.STRIPPED_SPRUCE_WOOD -> Material.SPRUCE_LOG
            Material.STRIPPED_JUNGLE_LOG, Material.JUNGLE_WOOD, Material.STRIPPED_JUNGLE_WOOD -> Material.JUNGLE_LOG
            Material.STRIPPED_ACACIA_LOG, Material.ACACIA_WOOD, Material.STRIPPED_ACACIA_WOOD -> Material.ACACIA_LOG
            Material.STRIPPED_DARK_OAK_LOG, Material.DARK_OAK_WOOD, Material.STRIPPED_DARK_OAK_WOOD -> Material.DARK_OAK_LOG
            Material.STRIPPED_MANGROVE_LOG, Material.MANGROVE_WOOD, Material.STRIPPED_MANGROVE_WOOD -> Material.MANGROVE_LOG
            Material.STRIPPED_CHERRY_LOG, Material.CHERRY_WOOD, Material.STRIPPED_CHERRY_WOOD -> Material.CHERRY_LOG
            Material.STRIPPED_CRIMSON_STEM, Material.CRIMSON_HYPHAE, Material.STRIPPED_CRIMSON_HYPHAE -> Material.CRIMSON_STEM
            Material.STRIPPED_WARPED_STEM, Material.WARPED_HYPHAE, Material.STRIPPED_WARPED_HYPHAE -> Material.WARPED_STEM
            else -> if (material in treeLogMaterials) material else null
        }
    }

    private fun getAllWoodMaterials(): Set<Material> {
        return treeLogMaterials + strippedLogMaterials + woodMaterials
    }
}