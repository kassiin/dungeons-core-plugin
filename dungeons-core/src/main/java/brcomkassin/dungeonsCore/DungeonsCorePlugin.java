package brcomkassin.dungeonsCore;

import brcomkassin.api.DungeonsModuleRegistry;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.api.WeaponAPI;
import brcomkassin.dungeonsAttributes.DungeonsAttributesModule;
import brcomkassin.dungeonsAttributes.api.AttributeAPI;
import brcomkassin.dungeonsClass.DungeonsClassModule;
import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsEventListening.DungeonsEventsModule;
import brcomkassin.dungeonsForge.DungeonsForgeModule;
import brcomkassin.dungeonsVisualEffectsLib.DungeonsVisualEffectsModule;
import brcomkassin.dungeonstranslator.DungeonsTranslatorModule;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

public final class DungeonsCorePlugin extends JavaPlugin {

    @Getter
    private static DungeonsCorePlugin instance;
    public static TranslatorPrefix ATTRIBUTES_PREFIX;
    public static TranslatorPrefix TRANSLATOR_PREFIX;
    public static TranslatorPrefix WEAPON_PREFIX;
    public static TranslatorPrefix CLASS_PREFIX;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        DungeonsModuleRegistry.register(new DungeonWeaponsModule(this));
        DungeonsModuleRegistry.register(new DungeonsCratesModule(this));
        DungeonsModuleRegistry.register(new DungeonsTranslatorModule(this));
        DungeonsModuleRegistry.register(new DungeonsClassModule(this));
        DungeonsModuleRegistry.register(new DungeonsVisualEffectsModule(this));
        DungeonsModuleRegistry.register(new DungeonsAttributesModule(this));
        DungeonsModuleRegistry.register(new DungeonsEventsModule(this));
        DungeonsModuleRegistry.register(new DungeonsForgeModule(this));

        //   KColoredLogger.info(PluginLogMessages.coreInitialized());
        //   KColoredLogger.info(PluginLogMessages.weaponsLoaded());
        //   KColoredLogger.info(PluginLogMessages.attributesReady());
        //   KColoredLogger.info(PluginLogMessages.classesReady());
        //   KColoredLogger.info(PluginLogMessages.visualEffectsOnline());
        //   KColoredLogger.info(PluginLogMessages.translatorActive());

        TRANSLATOR_PREFIX = DungeonsTranslatorModule.getPrefix();
        WEAPON_PREFIX = DungeonWeaponsModule.getPrefix();
        ATTRIBUTES_PREFIX = DungeonsAttributesModule.getPrefix();
    }

    @Override
    public void onDisable() {
    }

    public static TranslatorAPI translatorAPI(TranslatorPrefix prefix) {
        return TranslatorAPI.of(prefix);
    }

    public static AttributeAPI attributeAPI() {
        return AttributeAPI.of();
    }

    public static WeaponAPI weaponAPI() {
        return WeaponAPI.of();
    }

}

