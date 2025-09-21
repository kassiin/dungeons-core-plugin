package brcomkassin.dungeonsClass.initializer;

import brcomkassin.dungeonsClass.DungeonClassExpansion;
import brcomkassin.dungeonsClass.api.DungeonClassAPI;
import brcomkassin.dungeonsClass.commands.DungeonClassCommand;
import brcomkassin.dungeonsClass.data.DatabaseSource;
import brcomkassin.dungeonsClass.data.repository.CachedClassRepository;
import brcomkassin.dungeonsClass.data.repository.IClassRepository;
import brcomkassin.dungeonsClass.data.repository.MySqlMemberClassRepository;
import brcomkassin.dungeonsClass.internal.DungeonClassProvider;
import brcomkassin.dungeonsClass.listener.DungeonClassEvents;
import brcomkassin.dungeonsClass.registry.DungeonClassLoader;
import brcomkassin.dungeonsClass.registry.DungeonClassLoaderImpl;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class DungeonClassInitializer {

    private final JavaPlugin plugin;
    private final DungeonClassProvider provider;
    private final DungeonClassLoader classLoader;

    private DungeonClassInitializer(JavaPlugin plugin) {
        this.plugin = plugin;

        DatabaseSource databaseSource = DatabaseSource.create(plugin);

        IClassRepository mysqlRepo = new MySqlMemberClassRepository(databaseSource.getSource());
        IClassRepository cachedRepo = new CachedClassRepository(mysqlRepo);

        this.provider = new DungeonClassProvider(cachedRepo);

        this.classLoader = new DungeonClassLoaderImpl(plugin, provider);
        DungeonClassAPI.create(provider);
    }

    public static DungeonClassInitializer of(JavaPlugin plugin) {
        return new DungeonClassInitializer(plugin);
    }

    public void enable() {
        classLoader.loadClasses();
        registerCommands();
        registerEvents();
        new DungeonClassExpansion(provider.getDungeonClassService()).register();
    }

    public void disable() {
    }

    private void registerCommands() {
        plugin.getCommand("d-classe").setExecutor(new DungeonClassCommand(provider));
    }

    private void registerEvents() {
        plugin.getServer().getPluginManager()
                .registerEvents(new DungeonClassEvents(plugin, provider.getDungeonClassService()), plugin);
    }
}
