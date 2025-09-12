package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.registry.AbilityRegistry;

import java.util.List;
import java.util.function.Supplier;

public class AbilityLoader {

    public void loadAbilities(List<Supplier<WeaponAbility>> weaponAbilitySupplier) {
        weaponAbilitySupplier.forEach(supplier -> AbilityRegistry.registerAbility(supplier.get()));
    }

}
