package brcomkassin.collections;

import brcomkassin.collections.api.IPlayerCollectionsService;
import brcomkassin.collections.api.PlayerCollectionsService;
import brcomkassin.collections.configuration.CollectionConfigurationManager;
import brcomkassin.collections.configuration.ICollectionConfigurationManager;
import brcomkassin.collections.dao.cache.CollectionProgressionCaffeineCache;
import brcomkassin.collections.dao.repositories.CollectionProgressionRepository;
import brcomkassin.collections.dao.service.CollectionProgressionDaoService;
import brcomkassin.collections.database.DatabaseExecutorFactory;
import brcomkassin.collections.database.IDatabaseExecutor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class CollectionsPlugin extends JavaPlugin {

    private static CollectionsPlugin instance;

    private IDatabaseExecutor databaseExecutor;

    private ICollectionConfigurationManager collectionConfigurationManager;
    private CollectionProgressionDaoService collectionProgressionDaoService;

    private IPlayerCollectionsService playerCollectionsApi;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        databaseExecutor = DatabaseExecutorFactory.INSTANCE.createWithPlugin(instance);

        collectionConfigurationManager = new CollectionConfigurationManager(instance);

        collectionProgressionDaoService = new CollectionProgressionDaoService(
                new CollectionProgressionRepository(databaseExecutor),
                new CollectionProgressionCaffeineCache()
        );

        playerCollectionsApi = new PlayerCollectionsService(collectionProgressionDaoService, collectionConfigurationManager);

        Bukkit.getServicesManager().register(IPlayerCollectionsService.class, playerCollectionsApi, instance, ServicePriority.Normal);
    }

    @Override
    public void onDisable() {
        databaseExecutor.shutdown();
    }

    public static CollectionsPlugin getInstance() {
        return instance;
    }
}
