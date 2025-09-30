package brcomkassin.dungeonWeapons;

import brcomkassin.api.DungeonsModule;
import brcomkassin.commons.utils.Config;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonWeapons.ability.*;
import brcomkassin.dungeonWeapons.command.WeaponCommand;
import brcomkassin.dungeonWeapons.listeners.WeaponListener;
import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.weapon.item.WeaponLoader;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import lombok.Getter;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class DungeonWeaponsModule implements DungeonsModule {

    @Getter
    private static JavaPlugin plugin;
    @Getter
    private static NamespacedKey WEAPON_KEY;
    @Getter
    private static NamespacedKey WEAPON_ID_KEY;
    @Getter
    private static ProtocolManager protocolManager;
    @Getter
    private static WeaponLoader weaponLoader;

    public DungeonWeaponsModule(JavaPlugin plugin) {
        DungeonWeaponsModule.plugin = plugin;
    }

    @Override
    public void enable() {
        init();
        AbilityLoader abilityLoader = new AbilityLoader();
        abilityLoader.loadAbilities(List.of(JumpAbility::new,
                ConnectPlayersAbility::new,
                RepulsionWaveAbility::new,
                MeteorFallAbility::new,
                DemonicCircle::new,
                MagicAbility::new,
                RuptureAbility::new,
                BlazingUniverseAbility::new,
                FlameTigerAbility::new
        ));

        weaponLoader = new WeaponLoader(new Config(plugin, "weapons/weapons.yml"));
        weaponLoader.loadWeapons();
    }

    @Override
    public void disable() {
    }

    private void init() {
        KColoredLogger.info("&6[Dungeons-Weapons] Inicializado.");
        protocolManager = ProtocolLibrary.getProtocolManager();
        WEAPON_ID_KEY = new NamespacedKey(plugin, "weapon_id");
        WEAPON_KEY = new NamespacedKey(plugin, "weapon_data");
        WeaponManager weaponManager = WeaponManager.of(plugin);
        TranslatorAPI.init(plugin, getPrefix());

        plugin.getServer().getPluginManager().registerEvents(new WeaponListener(weaponManager), plugin);
        plugin.getCommand("d-weapon").setExecutor(new WeaponCommand(plugin));
    }

    public static TranslatorPrefix getPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonWeapons");
    }

    public static TranslatorAPI getTranslator() {
        return TranslatorAPI.of(getPrefix());
    }

}

