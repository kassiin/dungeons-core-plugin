package brcomkassin.dungeonsDungeon.dungeon.configuration;

import brcomkassin.commons.utils.Config;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.registry.GenericOptionalRegistry;
import brcomkassin.dungeonsDungeon.dungeon.Dungeon;
import brcomkassin.dungeonsDungeon.dungeon.Round;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class DungeonConfigurationInitializer implements ConfigurationInitializer {

    private final Config config;
    private final GenericOptionalRegistry<String, Map<Integer, Round>> roundsRepository; // NOVO
    private final GenericOptionalRegistry<String, Dungeon> dungeonRepository;

    public DungeonConfigurationInitializer(JavaPlugin plugin,
                                           GenericOptionalRegistry<String, Map<Integer, Round>> roundsRepository,
                                           GenericOptionalRegistry<String, Dungeon> dungeonRepository) {
        this.config = new Config(plugin, "dungeons/dungeons.yml");
        this.roundsRepository = roundsRepository;
        this.dungeonRepository = dungeonRepository;
    }

    @Override
    public void initializer() {
        ConfigurationSection rootSection = ConfigGuard.getSectionOrWarn(config, "dungeons");
        if (rootSection == null) return;

        for (String dungeonId : rootSection.getKeys(false)) {
            ConfigurationSection section = ConfigGuard.getSectionOrWarn(rootSection, dungeonId);
            if (section == null) continue;

            // 1. CARREGA CONFIGURAÇÕES BÁSICAS
            int maxPlayers = section.getInt("max-players", 1);
            int minPlayers = section.getInt("min-players", 1);
            String roundsFileId = section.getString("rounds-file", dungeonId);

            Optional<Map<Integer, Round>> roundsOpt = roundsRepository.get(roundsFileId);

            Map<Integer, Round> roundsMap = roundsOpt.orElseGet(TreeMap::new);

            if (roundsMap.isEmpty()) {
                KColoredLogger.warn("Dungeon '" + dungeonId + "' has no rounds loaded from ID: " + roundsFileId);
            }

            Dungeon dungeon = Dungeon.builder()
                    .name(dungeonId)
                    .maxPlayers(maxPlayers)
                    .minPlayers(minPlayers)
                    .rounds(roundsMap)
                    .build();

            dungeonRepository.register(dungeonId, dungeon);
            KColoredLogger.info("&6Registered dungeon: &6" + dungeonId + " &a(Rounds: " + roundsMap.size() + ")&6.");
        }
    }
}
