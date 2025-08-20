package brcomkassin.dungeonsVisualEffectsLib;

import brcomkassin.api.DungeonsModule;
import brcomkassin.commons.utils.KColoredLogger;

import brcomkassin.dungeonsVisualEffectsLib.listeners.ActiveModelDamageListener;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class DungeonsVisualEffectsModule implements DungeonsModule {
    private final JavaPlugin plugin;

    public DungeonsVisualEffectsModule(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void enable() {
        KColoredLogger.info("Plugin iniciado com sucesso!");
        VisualEffectScheduler.init(plugin);
        plugin.getServer().getPluginManager().registerEvents(new ActiveModelDamageListener(), plugin);
    }

    @Override
    public void disable() {
        KColoredLogger.info("Plugin DungeonsVisualEffectsModule desligado com sucesso!");
    }

}
