package brcomkassin.dungeonWeapons;

import brcomkassin.api.DungeonsModule;
import brcomkassin.dungeonWeapons.ability.ConnectPlayersAbility;
import brcomkassin.dungeonWeapons.ability.JumpAbility;
import brcomkassin.dungeonWeapons.ability.MeteorFallAbility;
import brcomkassin.dungeonWeapons.ability.RepulsionWaveAbility;
import brcomkassin.dungeonWeapons.initializer.WeaponInitializer;
import brcomkassin.dungeonWeapons.weapon.item.factory.BetaWeaponFactory;
import brcomkassin.dungeonWeapons.weapon.item.factory.BigBerthaFactory;
import brcomkassin.dungeonWeapons.weapon.item.factory.DawnLightFactory;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import brcomkassin.dungeonstranslator.api.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.PrefixProvider;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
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

    public DungeonWeaponsModule(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void enable() {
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
        weaponInitializer.registryWeapon("big_bertha", BigBerthaFactory::new);
        weaponInitializer.registryWeapon("beta", BetaWeaponFactory::new);
        weaponInitializer.registryWeapon("dawn_light", DawnLightFactory::new);
    }

    @Override
    public void disable() {

    }

    public static TranslatorPrefix getPrefix() {
        return PrefixProvider.getTranslatorPrefix("DungeonWeapons");
    }

}

