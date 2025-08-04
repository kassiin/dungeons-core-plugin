package brcomkassin.dungeonsClass.initializer;

import brcomkassin.dungeonsClass.DungeonClassExpansion;
import brcomkassin.dungeonsClass.api.DungeonClassAPI;
import brcomkassin.dungeonsClass.commands.DungeonClassCommand;
import brcomkassin.dungeonsClass.data.cache.DungeonClassInMemory;
import brcomkassin.dungeonsClass.data.service.DungeonClassService;
import brcomkassin.dungeonsClass.data.DatabaseSource;
import brcomkassin.dungeonsClass.data.repository.MemberClassImpl;
import brcomkassin.dungeonsClass.data.repository.MemberClassRepository;
import brcomkassin.dungeonsClass.listener.DungeonClassEvents;
import brcomkassin.dungeonsClass.internal.DungeonClassProvider;
import brcomkassin.dungeonsClass.registry.DungeonClassLoader;
import brcomkassin.dungeonsClass.registry.DungeonClassLoaderImpl;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class DungeonClassInitializer {

    private final DungeonClassLoader classLoader;
    private final JavaPlugin plugin;
    private final DungeonClassProvider provider;
    private final DungeonClassService dungeonClassService;

    private DungeonClassInitializer(JavaPlugin plugin) {
        this.plugin = plugin;

        final DatabaseSource databaseSource = DatabaseSource.create(plugin);
        final MemberClassRepository repository = new MemberClassImpl(databaseSource.getSource());
        final DungeonClassInMemory dungeonClassInMemory = new DungeonClassInMemory();

        this.dungeonClassService = new DungeonClassService(repository, dungeonClassInMemory);

        this.provider = new DungeonClassProvider(dungeonClassService, dungeonClassInMemory);
        DungeonClassAPI.create(provider);
        this.classLoader = new DungeonClassLoaderImpl(plugin, provider);
    }

    public static DungeonClassInitializer of(JavaPlugin plugin) {
        return new DungeonClassInitializer(plugin);
    }

    public void enable() {
        classLoader.loadClasses();
        registerCommands();
        registerEvents();
        new DungeonClassExpansion(dungeonClassService).register();
    }

    public void disable() {

    }

    private void registerCommands() {
        plugin.getCommand("d-classe").setExecutor(new DungeonClassCommand(provider));
    }

    private void registerEvents() {
        plugin.getServer().getPluginManager().registerEvents(new DungeonClassEvents(plugin, dungeonClassService), plugin);
        // plugin.getServer().getPluginManager().registerEvents(new AttributeGUIListener(provider), plugin);
    }

}
