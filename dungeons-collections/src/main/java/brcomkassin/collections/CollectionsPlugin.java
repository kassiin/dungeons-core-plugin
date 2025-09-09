package brcomkassin.collections;

import brcomkassin.collections.database.DatabaseExecutorFactory;
import brcomkassin.collections.database.IDatabaseExecutor;
import org.bukkit.plugin.java.JavaPlugin;

public final class CollectionsPlugin extends JavaPlugin {

    private static CollectionsPlugin instance;

    private IDatabaseExecutor databaseExecutor;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        databaseExecutor = DatabaseExecutorFactory.INSTANCE.createWithPlugin(instance);
    }

    public static CollectionsPlugin getInstance() {
        return instance;
    }

    public IDatabaseExecutor getDatabaseExecutor() {
        return databaseExecutor;
    }
}
