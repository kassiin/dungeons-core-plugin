package brcomkassin.collections

import brcomkassin.collections.api.CollectionRegistryService
import brcomkassin.collections.api.ICollectionRegistryService
import brcomkassin.collections.api.ICollectionProgressionService
import brcomkassin.collections.api.CollectionProgressionService
import brcomkassin.collections.command.CollectionsCommand
import brcomkassin.collections.configuration.CollectionConfigurationManager
import brcomkassin.collections.dao.cache.CollectionProgressionCaffeineCache
import brcomkassin.collections.dao.repositories.CollectionProgressionRepository
import brcomkassin.collections.dao.service.CollectionProgressionDaoService
import brcomkassin.collections.database.DatabaseExecutorFactory
import brcomkassin.collections.database.IDatabaseExecutor
import brcomkassin.collections.inventories.CollectionsInventoriesService
import brcomkassin.collections.listener.*
import co.aikar.commands.PaperCommandManager
import kotlinx.coroutines.*
import org.bukkit.Bukkit
import org.bukkit.plugin.ServicePriority
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.scheduler.BukkitScheduler
import kotlin.coroutines.CoroutineContext

class CollectionsPlugin : JavaPlugin() {

    private lateinit var databaseExecutor: IDatabaseExecutor

    private lateinit var coroutineScope: CoroutineScope
    private lateinit var mainThreadDispatcher: CoroutineDispatcher

    companion object {
        lateinit var instance: CollectionsPlugin
            private set
    }

    override fun onLoad() {
        instance = this
    }

    override fun onEnable() {
        saveDefaultConfig()

        coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
        mainThreadDispatcher = Bukkit.getScheduler().asCoroutineDispatcher(this)

        databaseExecutor = DatabaseExecutorFactory.createWithPlugin(this)

        val collectionConfigurationManager = CollectionConfigurationManager(this)

        val collectionProgressionDaoService = CollectionProgressionDaoService(
            CollectionProgressionRepository(databaseExecutor),
            CollectionProgressionCaffeineCache()
        )

        val playerCollectionsService = CollectionProgressionService(collectionProgressionDaoService, collectionConfigurationManager, mainThreadDispatcher)
        val collectionRegistryService = CollectionRegistryService(collectionConfigurationManager)

        val inventoriesService = CollectionsInventoriesService(this, collectionRegistryService, playerCollectionsService, coroutineScope)

        val paperCommandManager = PaperCommandManager(this)
        val collectionsCommand = CollectionsCommand(inventoriesService)
        paperCommandManager.registerCommand(collectionsCommand)

        server.servicesManager.register(ICollectionProgressionService::class.java, playerCollectionsService, this, ServicePriority.Normal)
        server.servicesManager.register(ICollectionRegistryService::class.java, collectionRegistryService, this, ServicePriority.Normal)

        server.pluginManager.registerEvents(BlockBreakListener(playerCollectionsService, collectionRegistryService, coroutineScope), this)
        server.pluginManager.registerEvents(EntityDeathListener(playerCollectionsService, collectionRegistryService, coroutineScope), this)
        server.pluginManager.registerEvents(PlayerFishListener(playerCollectionsService, collectionRegistryService, coroutineScope), this)
        server.pluginManager.registerEvents(PlayerUnlockingNewCollectionListener(), this)
        server.pluginManager.registerEvents(PlayerNewCollectionStageListener(), this)
    }

    override fun onDisable() {
        if (::databaseExecutor.isInitialized) {
            databaseExecutor.shutdown()
        }
        if (::coroutineScope.isInitialized) {
            coroutineScope.cancel()
        }
    }
}

fun BukkitScheduler.asCoroutineDispatcher(plugin: JavaPlugin): CoroutineDispatcher {
    return object : CoroutineDispatcher() {
        override fun dispatch(context: CoroutineContext, block: Runnable) {
            if (plugin.isEnabled) {
                this@asCoroutineDispatcher.runTask(plugin, block)
            }
        }
    }
}