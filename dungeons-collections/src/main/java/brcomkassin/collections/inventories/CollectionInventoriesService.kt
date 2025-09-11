package brcomkassin.collections.inventories

import brcomkassin.collections.api.ICollectionProgressionService
import brcomkassin.collections.api.ICollectionRegistryService
import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.model.CollectionConfiguration
import brcomkassin.collections.configuration.model.CollectionStageConfiguration
import brcomkassin.collections.util.NumberFormatter
import brcomkassin.collections.util.RomanNumberUtil
import dev.triumphteam.gui.builder.item.ItemBuilder
import dev.triumphteam.gui.guis.Gui
import dev.triumphteam.gui.guis.GuiItem
import kotlinx.coroutines.*
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemFlag
import org.bukkit.plugin.java.JavaPlugin
import kotlin.math.ceil

class CollectionInventoriesService(
    private val plugin: JavaPlugin,
    private val registryService: ICollectionRegistryService,
    private val collectionProgressionService: ICollectionProgressionService,
    private val scope: CoroutineScope
) : ICollectionInventoriesService {

    private val listContentSlots = listOf(
        10, 11, 12, 13, 14, 15, 16,
        19, 20, 21, 22, 23, 24, 25,
        28, 29, 30, 31, 32, 33, 34
    )
    private val listPageSize = listContentSlots.size

    override fun openMainMenu(player: Player) {
        scope.launch {
            val gui = Gui.gui()
                .title(Component.text("Tipos de Coleções"))
                .rows(3)
                .disableAllInteractions()
                .create()

            val positions = mapOf(
                CollectionType.MINING to 10,
                CollectionType.FISHING to 11,
                CollectionType.COMBAT to 13,
                CollectionType.FORAGING to 15,
                CollectionType.FARMING to 16
            )

            positions.forEach { (type, slot) ->
                val collections = registryService.getCollectionsByType(type)
                val completed = collections.count {
                    runCatching { collectionProgressionService.hasCollectionProgression(player, it.id) }.getOrElse { false }
                }

                val item = ItemBuilder.from(type.icon ?: Material.BOOK)
                    .name(Component.text(type.displayName).color(NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false))
                    .lore(
                        Component.text("Veja as coleções de " + type.displayName).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                        Component.empty(),
                        Component.text("Clique para ver mais").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)
                    )
                    .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ITEM_SPECIFICS)
                    .asGuiItem { openCollectionList(player, type) }

                gui.setItem(slot, item)
            }

            runOnMainThread { gui.open(player) }
        }
    }

    override fun openCollectionList(player: Player, type: CollectionType, page: Int) {
        scope.launch {
            val collections = registryService.getCollectionsByType(type)
            val totalPages = ceil(collections.size.toDouble() / listPageSize).toInt().coerceAtLeast(1)

            val gui = Gui.gui()
                .title(Component.text(type.displayName))
                .rows(5)
                .disableAllInteractions()
                .create()

            val pageCollections = collections.drop(page * listPageSize).take(listPageSize)

            pageCollections.forEachIndexed { index, collection ->
                val guiItem = createCollectionItem(player, collection)
                gui.setItem(listContentSlots[index], guiItem)
            }

            gui.setItem(40, ItemBuilder.from(Material.ARROW)
                .name(Component.text("Voltar").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ITEM_SPECIFICS)
                .asGuiItem { openMainMenu(player) })

            if (page > 0) {
                gui.setItem(18, ItemBuilder.from(Material.ARROW)
                    .name(Component.text("Página Anterior").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
                    .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ITEM_SPECIFICS)
                    .asGuiItem {
                        openCollectionList(player, type, page - 1)
                    })
            }

            if (page < totalPages - 1) {
                gui.setItem(26, ItemBuilder.from(Material.ARROW)
                    .name(Component.text("Próxima Página").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
                    .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ITEM_SPECIFICS)
                    .asGuiItem {
                        openCollectionList(player, type, page + 1)
                    })
            }

            runOnMainThread { gui.open(player) }
        }
    }

    override fun openCollectionStages(player: Player, collection: CollectionConfiguration, page: Int) {
        scope.launch {
            val stages = collection.stages.sortedBy { it.stage }
            val totalPages = ceil(stages.size.toDouble() / listPageSize).toInt().coerceAtLeast(1)

            val plainTitle = LegacyComponentSerializer.legacyAmpersand().deserialize(collection.settings.displayName).content()

            val gui = Gui.gui()
                .title(Component.text(plainTitle))
                .rows(5)
                .disableAllInteractions()
                .create()

            val pageStages = stages.drop(page * listPageSize).take(listPageSize)

            pageStages.forEachIndexed { index, stage ->
                val guiItem = createStageItem(player, collection, stage)
                gui.setItem(listContentSlots[index], guiItem)
            }

            gui.setItem(40, ItemBuilder.from(Material.ARROW)
                .name(Component.text("« Voltar").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ITEM_SPECIFICS)
                .asGuiItem {
                    openCollectionList(player, collection.type)
                })

            if (page > 0) {
                gui.setItem(18, ItemBuilder.from(Material.ARROW)
                    .name(Component.text("« Página Anterior").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
                    .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ITEM_SPECIFICS)
                    .asGuiItem {
                        openCollectionStages(player, collection, page - 1)
                    })
            }

            if (page < totalPages - 1) {
                gui.setItem(26, ItemBuilder.from(Material.ARROW)
                    .name(Component.text("Próxima Página »").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
                    .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ITEM_SPECIFICS)
                    .asGuiItem {
                        openCollectionStages(player, collection, page + 1)
                    })
            }

            runOnMainThread { gui.open(player) }
        }
    }

    private suspend fun createCollectionItem(player: Player, collection: CollectionConfiguration): GuiItem {
        val progression = runCatching { collectionProgressionService.getProgression(player, collection.id) }.getOrNull()

        return if (progression != null) {
            val maxStage = collection.stages.maxOfOrNull { it.stage } ?: 0
            val progressPercentage = if (maxStage > 0) ((progression.stage.toDouble() / maxStage) * 100).toInt() else 0
            val nextStageXp = runCatching { collectionProgressionService.getExperienceRemainingForNextStage(player, collection.id) }.getOrElse { 0.0 }

            val loreLines = mutableListOf<Component>().apply {
                add(Component.text("Veja todas as recompensas da ").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                add(Component.text("Coleção de ${collection.settings.displayName}").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                add(Component.empty())
                add(Component.text("Clique para ver mais.").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
            }

            ItemBuilder.from(collection.settings.icon)
                .name(Component.text(LegacyComponentSerializer.legacyAmpersand().deserialize(collection.settings.displayName).content()).color(NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false))
                .lore(*loreLines.toTypedArray())
                .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ITEM_SPECIFICS)
                .asGuiItem { openCollectionStages(player, collection) }
        } else {
            ItemBuilder.from(Material.RED_STAINED_GLASS_PANE)
                .name(Component.text("Coleção Bloqueada").color(NamedTextColor.RED).decoration(TextDecoration.ITALIC, false))
                .lore(
                    Component.empty(),
                    Component.text("Inicie a coleção para a desbloquear.").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                )
                .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ITEM_SPECIFICS)
                .asGuiItem()
        }
    }

    private suspend fun createStageItem(player: Player, collection: CollectionConfiguration, stage: CollectionStageConfiguration): GuiItem {
        val progression = runCatching { collectionProgressionService.getProgression(player, collection.id) }.getOrNull()
        val currentStage = progression?.stage ?: 0

        val (material, color, status) = when {
            currentStage >= stage.stage -> Triple(Material.LIME_STAINED_GLASS_PANE, NamedTextColor.GREEN, "COMPLETO")
            currentStage == stage.stage - 1 -> Triple(Material.YELLOW_STAINED_GLASS_PANE, NamedTextColor.YELLOW, "EM PROGRESSO")
            else -> Triple(Material.RED_STAINED_GLASS_PANE, NamedTextColor.RED, "BLOQUEADO")
        }

        val collectionName = LegacyComponentSerializer.legacyAmpersand().deserialize(collection.settings.displayName).content()
        val romanNumeral = RomanNumberUtil.toRoman(stage.stage)
        val stageTitle = "$collectionName $romanNumeral"

        val lore = mutableListOf<Component>().apply {
            val experienceFormatted = String.format("%.3f", stage.experienceRequired)

            val progressBars = 10
            val currentExp = progression?.experience ?: 0.0
            val requiredExp = stage.experienceRequired

            val filledBars = if (currentStage >= stage.stage) {
                progressBars
            } else if (currentStage == stage.stage - 1) {
                ((currentExp / requiredExp) * progressBars).toInt().coerceIn(0, progressBars)
            } else {
                0
            }

            val emptyBars = progressBars - filledBars

            val progressComponent = Component.text()

            if (filledBars > 0) {
                progressComponent.append(Component.text("-".repeat(filledBars)).color(NamedTextColor.GREEN))
            }

            if (emptyBars > 0) {
                progressComponent.append(Component.text("-".repeat(emptyBars)).color(NamedTextColor.GRAY))
            }

            val currentFormatted = NumberFormatter.format(currentExp)
            val requiredFormatted = NumberFormatter.format(requiredExp)

            when {
                currentStage >= stage.stage -> {
                    progressComponent.append(Component.text(" $requiredFormatted/$requiredFormatted").color(NamedTextColor.WHITE))
                }
                currentStage == stage.stage - 1 -> {
                    progressComponent.append(Component.text(" $currentFormatted/$requiredFormatted").color(NamedTextColor.WHITE))
                }
                else -> {
                    progressComponent.append(Component.text(" 0.000/$requiredFormatted").color(NamedTextColor.WHITE))
                }
            }

            add(progressComponent.build().decoration(TextDecoration.ITALIC, false))

            if (stage.rewards.isNotEmpty()) {
                add(Component.empty())
                stage.rewards.forEach { reward ->
                    add(Component.text(" ").color(NamedTextColor.GRAY).append(Component.text("• ").color(NamedTextColor.GRAY)).append(Component.text(reward.name).color(NamedTextColor.WHITE)).decoration(TextDecoration.ITALIC, false))
                }
                add(Component.empty())
            }
        }

        return ItemBuilder.from(material)
            .name(Component.text(stageTitle).color(color).decoration(TextDecoration.ITALIC, false))
            .lore(*lore.toTypedArray())
            .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ITEM_SPECIFICS)
            .asGuiItem()
    }

    private fun runOnMainThread(action: () -> Unit) {
        if (plugin.server.isPrimaryThread) {
            action()
        } else {
            plugin.server.scheduler.runTask(plugin, Runnable(action))
        }
    }
}