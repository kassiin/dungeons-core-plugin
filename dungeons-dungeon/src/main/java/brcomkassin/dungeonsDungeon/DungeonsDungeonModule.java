package brcomkassin.dungeonsDungeon;

import brcomkassin.api.DungeonsModule;
import brcomkassin.dungeonsDungeon.dungeon.DungeonContext;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

public final class DungeonsDungeonModule implements DungeonsModule {

    @Getter
    private static JavaPlugin plugin;
    @Getter
    private static DungeonContext dungeonContext;

    public DungeonsDungeonModule(JavaPlugin plugin) {
        DungeonsDungeonModule.plugin = plugin;
    }

    @Override
    public void enable() {
        TranslatorAPI.init(plugin, getPrefix());
        dungeonContext = DungeonContext.create(plugin);
    }

    private static TranslatorPrefix getPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonsDungeon");
    }

    public static TranslatorAPI getTranslator() {
        return TranslatorAPI.of(getPrefix());
    }

}
