package brcomkassin.collections.listener

import brcomkassin.collections.api.ICollectionRegistryService
import brcomkassin.collections.api.ICollectionProgressionService
import io.lumine.mythic.bukkit.MythicBukkit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDeathEvent

class EntityDeathListener(
    private val collectionsApi: ICollectionProgressionService,
    private val registryApi: ICollectionRegistryService,
    private val scope: CoroutineScope
) : Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onEntityDeath(event: EntityDeathEvent) {
        val entity = event.entity
        val player = entity.killer ?: return

        if (event.entity.type in registryApi.getVanillaEntityTypes()) {
            scope.launch {
                collectionsApi.addExperience(player, event.entity.type.name, 1.0)
            }
            return
        }

        val mythicApi = MythicBukkit.inst()
        if (mythicApi.mobManager.isMythicMob(entity)) {
            mythicApi.mobManager.getMythicMobInstance(entity)?.let { mythicMob ->
                val mobId = mythicMob.type.internalName.lowercase()
                if (mobId in registryApi.getCustomEntityIds()) {
                    scope.launch {
                        collectionsApi.addExperience(player, mobId, 1.0)
                    }
                    return
                }
            }
        }
    }
}
