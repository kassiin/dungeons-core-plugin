package brcomkassin.dungeonsAttributes;

import brcomkassin.api.DungeonsModule;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsAttributes.api.AttributeAPI;
import brcomkassin.dungeonsAttributes.commands.AttributeCommand;
import brcomkassin.dungeonstranslator.api.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class DungeonsAttributesModule implements DungeonsModule {

    private final JavaPlugin plugin;

    public DungeonsAttributesModule(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void enable() {
        KColoredLogger.info("&6[Dungeons-Attributes] Inicializado.");
        TranslatorAPI.init(plugin, getPrefix());
        AttributeAPI attributeAPI = AttributeAPI.of();
        plugin.getCommand("d-attribute").setExecutor(new AttributeCommand(attributeAPI));
    }

    @Override
    public void disable() {
    }

    public static TranslatorPrefix getPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonsAttributes");
    }

}
