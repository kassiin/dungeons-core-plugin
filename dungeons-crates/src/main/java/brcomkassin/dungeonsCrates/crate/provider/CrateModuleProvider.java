package brcomkassin.dungeonsCrates.crate.provider;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.animation.CrateAnimationFactory;
import brcomkassin.dungeonsCrates.crate.controller.CrateController;
import brcomkassin.dungeonsCrates.crate.cache.CrateRegistry;
import brcomkassin.dungeonsCrates.crate.cache.KeyRegistry;
import brcomkassin.dungeonsCrates.crate.cache.RewardRegistry;
import brcomkassin.dungeonsCrates.crate.factory.CrateFactory;
import brcomkassin.dungeonsCrates.crate.key.KeyItem;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import brcomkassin.dungeonsCrates.crate.rewards.RewardFactory;
import brcomkassin.dungeonsCrates.crate.loader.CrateConfigurationLoader;
import brcomkassin.dungeonsCrates.crate.service.CrateService;
import brcomkassin.dungeonsCrates.crate.rewards.RewardChanceService;
import brcomkassin.dungeonsCrates.crate.utils.DeathBlocker;
import org.bukkit.plugin.java.JavaPlugin;

public class CrateModuleProvider {

    private final JavaPlugin plugin;

    public final GenericRegistry<String, Crate> crateRegistry = new CrateRegistry();
    public final GenericRegistry<String, Reward> rewardRegistry = new RewardRegistry();
    public final GenericRegistry<String, KeyItem> keyRegistry = new KeyRegistry();

    public final DeathBlocker deathBlocker = new DeathBlocker();
    public final RewardChanceService normalizer = new RewardChanceService();

    public final RewardFactory rewardFactory = new RewardFactory();
    public final CrateFactory crateFactory;
    public final CrateService crateService;
    public final CrateAnimationFactory animationFactory = new CrateAnimationFactory();

    public final CrateController crateController;
    public final CrateConfigurationLoader crateConfigurationLoader;

    public CrateModuleProvider(JavaPlugin plugin) {
        this.plugin = plugin;
        this.crateFactory = new CrateFactory(rewardRegistry, crateRegistry, keyRegistry, normalizer, animationFactory);
        this.crateConfigurationLoader = new CrateConfigurationLoader(plugin, rewardRegistry, rewardFactory, crateFactory);
        this.crateController = new CrateController(crateConfigurationLoader, crateRegistry, rewardRegistry);
        this.crateService = new CrateService(crateRegistry, keyRegistry, crateController, normalizer);
    }

}
