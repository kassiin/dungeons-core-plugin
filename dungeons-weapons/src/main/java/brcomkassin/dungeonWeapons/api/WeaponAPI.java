package brcomkassin.dungeonWeapons.api;

import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.registry.AbilityRegistry;
import brcomkassin.dungeonWeapons.registry.WeaponRegistry;
import brcomkassin.dungeonWeapons.weapon.item.factory.WeaponFactory;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class WeaponAPI {

    private static final WeaponAPI INSTANCE = new WeaponAPI();

    private WeaponAPI() {
    }

    /**
     * Retorna a instância singleton da API.
     */
    public static WeaponAPI of() {
        return INSTANCE;
    }

    /**
     * Registra uma nova arma com tipo genérico.
     *
     * @param genericType Tipo genérico (ex: "dawn_light", "beta", etc.)
     * @param factory     Fábrica da arma (WeaponFactory)
     */
    public void registerWeapon(String genericType, Supplier<WeaponFactory> factory) {
        WeaponRegistry.register(genericType, factory.get());
    }

    /**
     * Registra uma nova habilidade de arma.
     *
     * @param supplier Instância de habilidade.
     */
    public void registerAbility(Supplier<WeaponAbility> supplier) {
        WeaponAbility ability = supplier.get();
        AbilityRegistry.registerAbility(ability);
    }

    /**
     * Registra múltiplas armas de uma vez.
     */
    public void registerWeapons(Map<String, Supplier<WeaponFactory>> weapons) {
        weapons.forEach(this::registerWeapon);
    }

    /**
     * Registra múltiplas habilidades de uma vez.
     */
    public void registerAbilities(List<Supplier<WeaponAbility>> abilities) {
        for (Supplier<WeaponAbility> supplier : abilities) {
            registerAbility(supplier);
        }
    }
}
