package brcomkassin.dungeonsForge;

import brcomkassin.api.DungeonsModule;
import brcomkassin.dungeonsForge.forge.listeners.*;
import brcomkassin.dungeonsForge.forge.provider.ForgeProvider;
import brcomkassin.dungeonsForge.forge.animation.WeaponDisplayAnimation;
import brcomkassin.dungeonsForge.forge.commands.ForgeCommand;
import brcomkassin.dungeonsForge.forge.facade.ForgeFacade;
import brcomkassin.dungeonsForge.forge.recipe.ForgeRecipeConfiguration;
import brcomkassin.dungeonsForge.forge.recipe.ForgeRecipeRegistry;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.Getter;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

@Getter
public final class DungeonsForgeModule implements DungeonsModule {

    @Getter
    private static JavaPlugin plugin;
    @Getter
    private static ForgeProvider forgeProvider;


    public DungeonsForgeModule(JavaPlugin plugin) {
        DungeonsForgeModule.plugin = plugin;
    }

    @Override
    public void enable() {
        TranslatorAPI.init(plugin, getPrefix());
        forgeProvider = ForgeProvider.getInstance();

        ForgeFacade forgeFacade = forgeProvider.getForgeFacade();
        forgeFacade.init();

        ForgeRecipeRegistry forgeRecipeRegistry = forgeFacade.getForgeRecipeConfiguration().loadFromConfig();

        plugin.getCommand("d-forge").setExecutor(new ForgeCommand(forgeFacade));

        registerEvents(
                new ForgeBlockBreakListener(forgeFacade),
                new ForgeInteractionListener(forgeFacade),
                new ForgeCreationListener(forgeFacade),
                new WeaponForgeListener(new WeaponDisplayAnimation(), forgeFacade, forgeRecipeRegistry),
                new ForgePointListener(forgeFacade),
                new ForgeConfiguratorListener()
        );

    }

    private void registerEvents(Listener... listeners) {
        Arrays.stream(listeners).forEach(listener -> plugin.getServer().getPluginManager().registerEvents(listener, plugin));
    }

    private static TranslatorPrefix getPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonsForge");
    }

    public static TranslatorAPI getTranslator() {
        return TranslatorAPI.of(getPrefix());
    }

}
