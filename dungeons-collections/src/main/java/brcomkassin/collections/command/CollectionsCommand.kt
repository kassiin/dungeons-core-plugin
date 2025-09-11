package brcomkassin.collections.command

import brcomkassin.collections.inventories.CollectionsInventoriesService
import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.*
import org.bukkit.entity.Player

@CommandAlias("collections|collection|coll|colecoes")
class CollectionsCommand(private val guiManager: CollectionsInventoriesService) : BaseCommand() {

    @Default
    @Description("Abrir menu de coleções")
    fun onDefault(player: Player) {
        guiManager.openMainMenu(player)
    }
}
