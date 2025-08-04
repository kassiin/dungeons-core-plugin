package brcomkassin.dungeonstranslator;

import brcomkassin.api.DungeonsModule;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonstranslator.commands.LangCommand;
import brcomkassin.dungeonstranslator.initializer.LangInitializer;
import brcomkassin.dungeonstranslator.lang.LangFileGenerator;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

public class DungeonsTranslatorModule implements DungeonsModule {

    @Getter
    private LangFileGenerator langFileGenerator;
    private final JavaPlugin plugin;

    public DungeonsTranslatorModule(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void enable() {
        KColoredLogger.info("&6Iniciando o sistema de tradução para o plugin: " + getPrefix());
        langFileGenerator = new LangFileGenerator(plugin, getPrefix());
        LangInitializer translatorInitializer = LangInitializer.of(plugin);
        translatorInitializer.init(getPrefix(), langFileGenerator);
        plugin.getCommand("d-lang").setExecutor(new LangCommand(plugin));
        KColoredLogger.info("&aSistema de tradução iniciado com sucesso!");
    }

    @Override
    public void disable() {

    }

    public static TranslatorPrefix getPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonsTranslator");
    }

}
