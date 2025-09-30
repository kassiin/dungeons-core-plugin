package brcomkassin.dungeonsCrates.crate.loader;

import brcomkassin.commons.utils.Config;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.crate.factory.CrateFactory;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import brcomkassin.dungeonsCrates.crate.rewards.RewardFactory;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import javax.imageio.IIOException;

public class CrateConfigurationLoader {

    private final Config crateConfig;
    private final Config rewardConfig;
    private final GenericRegistry<String, Reward> rewardRegistry;
    private final CrateFactory crateFactory;
    private final RewardFactory rewardFactory;

    public CrateConfigurationLoader(JavaPlugin plugin,
                                    GenericRegistry<String, Reward> rewardRegistry,
                                    RewardFactory rewardFactory,
                                    CrateFactory crateFactory) {
        this.rewardRegistry = rewardRegistry;
        this.rewardFactory = rewardFactory;
        this.crateFactory = crateFactory;
        this.crateConfig = new Config(plugin, "crates/crates.yml");
        this.rewardConfig = new Config(plugin, "crates/rewards.yml");
    }

    public void load() {
        crateConfig.reloadDefaultConfig();
        rewardConfig.reloadDefaultConfig();
        loadRewards();
        loadCrates();
    }

    private void loadRewards() {
        ConfigurationSection section = rewardConfig.getConfigurationSection("rewards");
        if (section == null) {
            KColoredLogger.info("&eNenhuma seção 'rewards' encontrada em rewards.yml.");
            return;
        }

        if (section.getKeys(false).isEmpty()) {
            KColoredLogger.info("&eNenhuma recompensa encontrada em rewards.yml.");
            return;
        }

        for (String id : section.getKeys(false)) {
            ConfigurationSection rewardSec = section.getConfigurationSection(id);

            if (rewardSec == null) {
                KColoredLogger.error("&cA recompensa '&f" + id + "&c' não possui uma seção válida.");
                continue;
            }

            try {
                String type = rewardSec.getString("type", "ITEM").toUpperCase();
                Reward reward = rewardFactory.create(id, rewardSec);
                rewardRegistry.register(id, reward);
                KColoredLogger.info("&aRecompensa &f" + id + " &a(Tipo: &f" + type + "&a) carregada com sucesso.");
            } catch (Exception e) {
                KColoredLogger.error("&cFalha ao carregar a recompensa '&f" + id + "&c': &f" + e.getMessage());
            }
        }
    }

    private void loadCrates() {
        ConfigurationSection section = crateConfig.getConfigurationSection("crates");
        if (section == null) {
            KColoredLogger.info("&eNenhuma seção 'crates' encontrada em crates.yml.");
            return;
        }

        if (section.getKeys(false).isEmpty()) {
            KColoredLogger.info("&eNenhuma crate encontrada em crates.yml.");
            return;
        }

        for (String id : section.getKeys(false)) {
            ConfigurationSection crateSec = section.getConfigurationSection(id);
            if (crateSec == null) {
                KColoredLogger.error("&cA crate '&f" + id + "&c' não possui uma seção válida.");
                continue;
            }
            try {
                crateFactory.create(id, crateSec);
                KColoredLogger.info("&aCrate &f" + id + " &acarregada com sucesso.");
            } catch (Exception e) {
                KColoredLogger.error("&cFalha ao carregar a crate '&f" + id + "&c': &f" + e.getMessage());
            }
        }
    }
}