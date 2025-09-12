package brcomkassin.dungeonsCrates.crate.controller;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.loader.CrateConfigurationLoader;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;

public class CrateController {

    private final GenericRegistry<String, Crate> crateRegistry;
    private final GenericRegistry<String, Reward> rewardRegistry;
    private final CrateConfigurationLoader loader;

    public CrateController(CrateConfigurationLoader loader,
                           GenericRegistry<String, Crate> crateRegistry,
                           GenericRegistry<String, Reward> rewardRegistry) {
        this.loader = loader;
        this.crateRegistry = crateRegistry;
        this.rewardRegistry = rewardRegistry;
    }

    public void load() {
        loader.load();
    }

    public void reload() {
        crateRegistry.clear();
        rewardRegistry.clear();
        load();
    }

}
