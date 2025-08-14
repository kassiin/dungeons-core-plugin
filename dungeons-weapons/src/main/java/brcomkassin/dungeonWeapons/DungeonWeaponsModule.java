package brcomkassin.dungeonWeapons;

import brcomkassin.api.DungeonsModule;
import brcomkassin.dungeonWeapons.ability.*;
import brcomkassin.dungeonWeapons.initializer.WeaponInitializer;
import brcomkassin.dungeonWeapons.weapon.item.MagicWeapon;
import brcomkassin.dungeonWeapons.weapon.item.factory.BetaWeaponFactory;
import brcomkassin.dungeonWeapons.weapon.item.factory.BigBerthaFactory;
import brcomkassin.dungeonWeapons.weapon.item.factory.DawnLightFactory;
import brcomkassin.dungeonWeapons.weapon.item.factory.MagicWeaponFactory;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import brcomkassin.dungeonstranslator.api.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import lombok.Getter;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class DungeonWeaponsModule implements DungeonsModule {

    @Getter
    private static JavaPlugin plugin;
    @Getter
    private static NamespacedKey WEAPON_KEY;
    @Getter
    private static NamespacedKey WEAPON_ID_KEY;
    @Getter
    private static ProtocolManager protocolManager;

    public DungeonWeaponsModule(JavaPlugin plugin) {
        DungeonWeaponsModule.plugin = plugin;
    }

    @Override
    public void enable() {
        protocolManager = ProtocolLibrary.getProtocolManager();
        WEAPON_ID_KEY = new NamespacedKey(plugin, "weapon_id");
        WEAPON_KEY = new NamespacedKey(plugin, "weapon_data");
        VisualEffectScheduler.init(plugin);
        TranslatorAPI.init(plugin, getPrefix());

        WeaponInitializer weaponInitializer = WeaponInitializer.of(plugin);
        weaponInitializer.init();
        weaponInitializer.registryAbilities(JumpAbility::new);
        weaponInitializer.registryAbilities(ConnectPlayersAbility::new);
        weaponInitializer.registryAbilities(RepulsionWaveAbility::new);
        weaponInitializer.registryAbilities(MeteorFallAbility::new);
        weaponInitializer.registryAbilities(DemonicCircle::new);
        weaponInitializer.registryAbilities(MagicAbility::new);
        weaponInitializer.registryAbilities(BloodBoundBarrierAbility::new);
        weaponInitializer.registryAbilities(RuptureAbility::new);
        weaponInitializer.registryAbilities(BlazingUniverseAbility::new);
        weaponInitializer.registryAbilities(FlameTigerAbility::new);
        weaponInitializer.registryWeapon("big_bertha", BigBerthaFactory::new);
        weaponInitializer.registryWeapon("beta", BetaWeaponFactory::new);
        weaponInitializer.registryWeapon("dawn_light", DawnLightFactory::new);
        weaponInitializer.registryWeapon("magic", MagicWeaponFactory::new);
    }

    @Override
    public void disable() {

    }

    public static TranslatorPrefix getPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonWeapons");
    }

}

