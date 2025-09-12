package brcomkassin.dungeonsForge;

import brcomkassin.api.DungeonsModule;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class DungeonsForgeModule implements DungeonsModule {

    @Getter
    private static JavaPlugin plugin;

    public DungeonsForgeModule(JavaPlugin plugin) {
        DungeonsForgeModule.plugin = plugin;
    }

    @Override
    public void enable() {

    }

    public static TranslatorPrefix getPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonsForge");
    }

}
