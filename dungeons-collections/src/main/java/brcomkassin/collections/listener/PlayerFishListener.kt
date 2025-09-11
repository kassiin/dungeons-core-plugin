package brcomkassin.collections.listener

import brcomkassin.collections.api.ICollectionRegistryService
import brcomkassin.collections.api.ICollectionProgressionService
import dev.lone.itemsadder.api.CustomStack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.bukkit.entity.Item
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerFishEvent

class PlayerFishListener(
    private val collectionsApi: ICollectionProgressionService,
    private val registryApi: ICollectionRegistryService,
    private val scope: CoroutineScope
) : Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlayerFish(event: PlayerFishEvent) {
        if (event.state != PlayerFishEvent.State.CAUGHT_FISH) {
            return
        }

        val player = event.player
        val caughtItemEntity = event.caught as? Item ?: return
        val caughtItemStack = caughtItemEntity.itemStack

        val customStack = CustomStack.byItemStack(caughtItemStack)
        if (customStack != null) {
            if (customStack.namespacedID in registryApi.getCustomItemIds()) {
                scope.launch {
                    collectionsApi.addExperience(player, customStack.namespacedID, 1.0)
                }
                return
            }
        }

        if (caughtItemStack.type in registryApi.getVanillaItemTypes()) {
            scope.launch {
                collectionsApi.addExperience(player, caughtItemStack.type.name, 1.0)
            }
        }
    }
}