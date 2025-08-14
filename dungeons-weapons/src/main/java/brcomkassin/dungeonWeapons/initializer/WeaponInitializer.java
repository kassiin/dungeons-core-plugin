package brcomkassin.dungeonWeapons.initializer;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonWeapons.ability.AbilityListener;
import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.command.WeaponCommand;
import brcomkassin.dungeonWeapons.listeners.WeaponListener;
import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.registry.AbilityRegistry;
import brcomkassin.dungeonWeapons.registry.WeaponRegistry;
import brcomkassin.dungeonWeapons.weapon.item.factory.WeaponFactory;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.Supplier;

public class WeaponInitializer {

    private static WeaponInitializer INSTANCE;
    private final JavaPlugin plugin;

    private final WeaponManager weaponManager;

    private WeaponInitializer(JavaPlugin plugin) {
        this.plugin = plugin;
        weaponManager = WeaponManager.of(plugin);
    }

    public static WeaponInitializer of(JavaPlugin plugin) {
        if (INSTANCE == null) {
            INSTANCE = new WeaponInitializer(plugin);
        }
        return INSTANCE;
    }

    public void init() {
        enable();
    }

    private void enable() {
        KColoredLogger.info("&6[Dungeons-Weapons] Inicializado.");
        plugin.getServer().getPluginManager().registerEvents(new WeaponListener(weaponManager), plugin);
        plugin.getServer().getPluginManager().registerEvents(new AbilityListener(), plugin);
        plugin.getCommand("d-weapon").setExecutor(new WeaponCommand(plugin));
    }

    public void registryWeapon(String genericType, Supplier<WeaponFactory> factory) {
        WeaponRegistry.register(genericType, factory.get());
    }

    public void registryAbilities(Supplier<WeaponAbility> supplier) {
        WeaponAbility ability = supplier.get();
        AbilityRegistry.registerAbility(ability);
    }

}
