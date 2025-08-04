package brcomkassin.dungeonWeapons.registry;

import brcomkassin.dungeonWeapons.ability.utils.AvailableAbilities;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.data.WeaponData;
import brcomkassin.dungeonWeapons.weapon.item.factory.WeaponFactory;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class WeaponRegistry {

    private static final Map<String, WeaponFactory> REGISTERED_WEAPONS = new HashMap<>();

    private WeaponRegistry() {
    }

    public static void register(String name, WeaponFactory factory) {
        String key = name.toLowerCase();
        if (REGISTERED_WEAPONS.containsKey(key)) {
            throw new IllegalArgumentException("WeaponType '" + name + "' already registered.");
        }
        REGISTERED_WEAPONS.put(key, factory);
    }

    public static Weapon create(String name) {
        WeaponFactory factory = REGISTERED_WEAPONS.get(name.toLowerCase());
        if (factory == null) return null;
        return factory.create();
    }

    public static Weapon create(String name, WeaponData data) {
        WeaponInfo build = WeaponInfo.builder()
                .displayName(data.getDisplayName())
                .material(data.getMaterial())
                .generic(data.getGenericType())
                .availableAbilities(AvailableAbilities.of(data.getAbilities().stream().map(AbilityRegistry::getAbility).toList()))
                .particleMetadata(data.getParticleMetadata())
                .isCustomModelItem(data.isCustomModelItem())
                .build();

        WeaponFactory factory = REGISTERED_WEAPONS.get(name.toLowerCase());
        if (factory == null) return null;
        return factory.create(build);
    }

    public static Set<String> getRegisteredTypes() {
        return Collections.unmodifiableSet(REGISTERED_WEAPONS.keySet());
    }
}
