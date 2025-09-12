package brcomkassin.dungeonsClass;

import brcomkassin.api.DungeonsModule;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsClass.initializer.DungeonClassInitializer;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

public class DungeonsClassModule implements DungeonsModule {

    @Getter
    private final JavaPlugin plugin;
    private DungeonClassInitializer dungeonClassInitializer;

    public DungeonsClassModule(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void enable() {
        KColoredLogger.info("&6Iniciando o sistema de classes para o plugin: " + plugin.getName());
        TranslatorAPI.init(plugin, getPrefix());
        dungeonClassInitializer = DungeonClassInitializer.of(plugin);
        dungeonClassInitializer.enable();
        KColoredLogger.info("&aSistema de classes iniciado com sucesso!");
    }

    @Override
    public void disable() {
        dungeonClassInitializer.disable();
    }

    public static TranslatorPrefix getPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonsClass");
    }
}
