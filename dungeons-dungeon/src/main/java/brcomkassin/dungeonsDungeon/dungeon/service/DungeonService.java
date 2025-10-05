package brcomkassin.dungeonsDungeon.dungeon.service;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.registry.GenericOptionalRegistry;
import brcomkassin.dungeonsDungeon.dungeon.Dungeon;
import brcomkassin.dungeonsDungeon.dungeon.Round;
import brcomkassin.dungeonsDungeon.dungeon.configuration.ConfigurationInitializer;
import brcomkassin.dungeonsDungeon.dungeon.enemies.CustomEnemy;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DungeonService {

    private final GenericOptionalRegistry<String, Dungeon> dungeonRepository;
    private final GenericOptionalRegistry<String, Map<Integer, Round>> roundsRepository;
    private final GenericOptionalRegistry<String, CustomEnemy> enemiesRepository;
    private final List<ConfigurationInitializer> initializers;

    public DungeonService(GenericOptionalRegistry<String, Dungeon> dungeonRepository,
                          GenericOptionalRegistry<String, Map<Integer, Round>> roundsRepository,
                          GenericOptionalRegistry<String, CustomEnemy> enemiesRepository, List<ConfigurationInitializer> initializers) {
        this.dungeonRepository = dungeonRepository;
        this.roundsRepository = roundsRepository;
        this.enemiesRepository = enemiesRepository;
        this.initializers = initializers;
    }


    public Optional<Dungeon> findDungeon(String name) {
        return dungeonRepository.get(name);
    }

    public void preparingDungeon(Player player, Dungeon dungeon) {
        //   if (dungeon.getPlayers().size() < dungeon.getMaxPlayers()) {
        //       return;
        //   }
        startDungeon(player, dungeon);
    }

    private void startDungeon(Player player, Dungeon dungeon) {
        Round round = dungeon.nextRound().get();
        round.start(player.getLocation());
    }

    public Collection<Dungeon> getAllDungeons() {
        return dungeonRepository.getAllValues();
    }

    public void reload() {
        KColoredLogger.info("&eStarting configuration reload...");
        enemiesRepository.clear();
        roundsRepository.clear();
        dungeonRepository.clear();
        initializers.forEach(ConfigurationInitializer::initializer);
        KColoredLogger.info("&aConfiguration reload completed successfully!");
    }

}
