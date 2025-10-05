package brcomkassin.dungeonsEventListening;

import brcomkassin.api.DungeonsModule;
import brcomkassin.dungeonsEventListening.effect.PlayerMoveListener;
import brcomkassin.dungeonsEventListening.region.PlayerRegionSelection;
import brcomkassin.dungeonsEventListening.region.command.RegionCommand;
import brcomkassin.dungeonsEventListening.region.listeners.RegionEnterListener;
import brcomkassin.dungeonsEventListening.region.listeners.RegionLeaveListener;
import brcomkassin.dungeonsEventListening.region.listeners.RegionListener;
import brcomkassin.dungeonsEventListening.region.manager.RegionManager;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.Getter;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public final class DungeonsEventsModule implements DungeonsModule {

    @Getter
    private static JavaPlugin plugin;

    public DungeonsEventsModule(JavaPlugin plugin) {
        DungeonsEventsModule.plugin = plugin;
    }

    @Override
    public void enable() {
        TranslatorAPI.init(plugin, getPrefix());

        RegionManager regionManager = RegionManager.getInstance(plugin);
        PlayerRegionSelection selectionManager = new PlayerRegionSelection();

        registerEvents(
                new RegionListener(regionManager),
                new RegionEnterListener(regionManager),
                new RegionLeaveListener(regionManager)
        );

        plugin.getCommand("d-regions").setExecutor(new RegionCommand(regionManager, selectionManager));

        plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, regionManager::checkAllPlayers, 20L, 10L);
    }

    private void registerEvents(Listener... listeners) {
        Arrays.stream(listeners).forEach(listener -> plugin.getServer().getPluginManager().registerEvents(listener, plugin));
    }

    public static TranslatorPrefix getPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonsEvents");
    }

}

