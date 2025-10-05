package brcomkassin.dungeonsDungeon.dungeon.configuration;

import brcomkassin.commons.utils.Config;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.registry.GenericOptionalRegistry;
import brcomkassin.dungeonsDungeon.dungeon.Dungeon;
import brcomkassin.dungeonsDungeon.dungeon.Round;
import brcomkassin.dungeonsDungeon.dungeon.enemies.CustomEnemy;
import brcomkassin.dungeonsDungeon.dungeon.enemies.EnemySpawner;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class RoundConfigurationInitializer implements ConfigurationInitializer {

    private final Config config;
    private final GenericOptionalRegistry<String, CustomEnemy> enemiesRepository;
    private final GenericOptionalRegistry<String, Map<Integer, Round>> roundsRepository;

    public RoundConfigurationInitializer(JavaPlugin plugin,
                                         GenericOptionalRegistry<String, CustomEnemy> enemiesRepository,
                                         GenericOptionalRegistry<String, Map<Integer, Round>> roundsRepository) {
        this.config = new Config(plugin, "dungeons/rounds.yml");
        this.enemiesRepository = enemiesRepository;
        this.roundsRepository = roundsRepository;
    }

    @Override
    public void initializer() {
        ConfigurationSection rootSection = ConfigGuard.getSectionOrWarn(config, "rounds");
        if (rootSection == null) return;

        for (String dungeonId : rootSection.getKeys(false)) {
            ConfigurationSection dungeonRoundsSec = ConfigGuard.getSectionOrWarn(rootSection, dungeonId);
            if (dungeonRoundsSec == null) continue;

            Map<Integer, Round> roundsMap = new HashMap<>();

            for (String roundKey : dungeonRoundsSec.getKeys(false)) {
                ConfigurationSection roundSec = ConfigGuard.getSectionOrWarn(dungeonRoundsSec, roundKey);
                if (roundSec == null) continue;

                List<String> enemyIds = roundSec.getStringList("enemies");
                List<EnemySpawner> spawners = new ArrayList<>();

                for (String enemyId : enemyIds) {
                    Optional<CustomEnemy> enemyOpt = enemiesRepository.get(enemyId);
                    if (enemyOpt.isEmpty()) {
                        KColoredLogger.error("Enemy not found in cache: " + enemyId + ". Skipping.");
                        continue;
                    }
                    spawners.add(enemyOpt.get().toSpawner());
                }

                int roundNumber = Integer.parseInt(roundKey);
                Round round = new Round(spawners);
                roundsMap.put(roundNumber, round);
            }

            if (!roundsMap.isEmpty()) {
                roundsRepository.register(dungeonId, roundsMap);
                KColoredLogger.info("&aLoaded &e" + roundsMap.size() + " &arounds for rounds ID &6" + dungeonId + "&a.");
            }
        }
    }
}