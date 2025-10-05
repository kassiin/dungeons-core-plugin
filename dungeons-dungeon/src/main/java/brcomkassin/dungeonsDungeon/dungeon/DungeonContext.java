package brcomkassin.dungeonsDungeon.dungeon;

import brcomkassin.commons.utils.registry.GenericOptionalRegistry;
import brcomkassin.dungeonsDungeon.dungeon.command.DungeonCommand;
import brcomkassin.dungeonsDungeon.dungeon.configuration.ConfigurationInitializer;
import brcomkassin.dungeonsDungeon.dungeon.configuration.DungeonConfigurationInitializer;
import brcomkassin.dungeonsDungeon.dungeon.configuration.EnemiesConfigurationInitializer;
import brcomkassin.dungeonsDungeon.dungeon.configuration.RoundConfigurationInitializer;
import brcomkassin.dungeonsDungeon.dungeon.data.CachedDungeonRepository;
import brcomkassin.dungeonsDungeon.dungeon.data.CachedEnemiesRepository;
import brcomkassin.dungeonsDungeon.dungeon.data.CachedRoundsRepository;
import brcomkassin.dungeonsDungeon.dungeon.enemies.CustomEnemy;
import brcomkassin.dungeonsDungeon.dungeon.service.DungeonService;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;

public class DungeonContext {

    private static DungeonContext instance;
    @Getter
    private DungeonService dungeonService;

    private DungeonContext(JavaPlugin plugin) {
        GenericOptionalRegistry<String, CustomEnemy> cachedEnemiesRepository = new CachedEnemiesRepository();
        GenericOptionalRegistry<String, Map<Integer, Round>> cachedRoundsRepository = new CachedRoundsRepository();
        GenericOptionalRegistry<String, Dungeon> cachedDungeonsRepository = new CachedDungeonRepository();

        ConfigurationInitializer enemiesConfigurationInitializer = new EnemiesConfigurationInitializer(
                plugin,
                cachedEnemiesRepository);

        ConfigurationInitializer roundConfigurationInitializer = new RoundConfigurationInitializer(
                plugin,
                cachedEnemiesRepository,
                cachedRoundsRepository);

        ConfigurationInitializer dungeonsConfigurationInitializer = new DungeonConfigurationInitializer(
                plugin,
                cachedRoundsRepository,
                cachedDungeonsRepository);

        List<ConfigurationInitializer> initializers = List.of(
                enemiesConfigurationInitializer,
                roundConfigurationInitializer,
                dungeonsConfigurationInitializer);

        this.dungeonService = new DungeonService(
                cachedDungeonsRepository,
                cachedRoundsRepository,
                cachedEnemiesRepository,
                initializers);

        initializers.forEach(ConfigurationInitializer::initializer);
        plugin.getCommand("d-dungeon").setExecutor(new DungeonCommand(dungeonService));
    }

    public static DungeonContext create(JavaPlugin plugin) {
        if (instance == null) {
            instance = new DungeonContext(plugin);
        }
        return instance;
    }

}
