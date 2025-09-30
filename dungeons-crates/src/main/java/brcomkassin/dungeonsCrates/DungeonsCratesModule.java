package brcomkassin.dungeonsCrates;

import brcomkassin.api.DungeonsModule;
import brcomkassin.commons.utils.vault.KEconomyProvider;
import brcomkassin.commons.utils.vault.KEconomyService;
import brcomkassin.dungeonsCrates.crate.command.CrateCommand;
import brcomkassin.dungeonsCrates.crate.listeners.*;
import brcomkassin.dungeonsCrates.crate.provider.CrateModuleProvider;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.Getter;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class DungeonsCratesModule implements DungeonsModule {

    @Getter
    private static JavaPlugin plugin;
    private final CrateModuleProvider provider;
    @Getter
    private static KEconomyService economyService;

    public DungeonsCratesModule(JavaPlugin plugin) {
        DungeonsCratesModule.plugin = plugin;
        this.provider = new CrateModuleProvider(plugin);
    }

    @Override
    public void enable() {
        TranslatorAPI.init(plugin, getTranslatorPrefix());

        KEconomyProvider economyProvider = new KEconomyProvider(plugin);
        economyService = economyProvider.getEconomyService();

        provider.crateController.load();

        plugin.getCommand("d-crates").setExecutor(new CrateCommand(provider.crateService, provider.crateRegistry));

        registerListeners(
                new CrateBlockPlaceListener(provider.crateRegistry),
                new CrateInteractListener(provider.crateRegistry, provider.keyRegistry, provider.crateService),
                new CrateDeathListener(provider.deathBlocker),
                new CrateOpenListener(),
                new CrateSummonListener(provider.crateRegistry, provider.crateService, provider.deathBlocker),
                new CrateAnimationListener()
        );

    }

    private void registerListeners(Listener... listeners) {
        for (Listener listener : listeners) {
            plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        }
    }

    private static TranslatorPrefix getTranslatorPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonCrates");
    }

    public static TranslatorAPI getTranslator() {
        return TranslatorAPI.of(getTranslatorPrefix());
    }

}
