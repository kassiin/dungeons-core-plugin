package brcomkassin.dungeonsDungeon.dungeon.configuration;

import brcomkassin.commons.utils.Config;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.registry.GenericOptionalRegistry;
import brcomkassin.dungeonsDungeon.dungeon.enemies.CustomEnemy;
import brcomkassin.dungeonsDungeon.dungeon.enemies.factory.EnemyFactory;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

public class EnemiesConfigurationInitializer implements ConfigurationInitializer {

    private final Config config;
    private final EnemyFactory enemyFactory;
    private final GenericOptionalRegistry<String, CustomEnemy> cachedEnemiesRepository;

    public EnemiesConfigurationInitializer(JavaPlugin plugin,
                                           GenericOptionalRegistry<String, CustomEnemy> cachedEnemiesRepository) {
        this.config = new Config(plugin, "dungeons/enemies.yml");
        this.cachedEnemiesRepository = cachedEnemiesRepository;
        this.enemyFactory = new EnemyFactory();
    }

    @Override
    public void initializer() {
        ConfigurationSection rootSection = ConfigGuard.getSectionOrWarn(config, "enemies");

        if (rootSection == null) return;

        rootSection.getKeys(false).forEach(key -> {
            String enemyType = rootSection.getString(key + ".type");
            String enemyId = enemyType + ":" + key;
            CustomEnemy enemy = enemyFactory.createEnemy(rootSection, enemyId);
            cachedEnemiesRepository.register(enemyId, enemy);

            KColoredLogger.info("&6Registered enemy: &6[ " + enemyId + " ]&6.");
            KColoredLogger.info("&6Registered enemy type: &6" + enemy.getType() + "&6.");
        });

    }
}
