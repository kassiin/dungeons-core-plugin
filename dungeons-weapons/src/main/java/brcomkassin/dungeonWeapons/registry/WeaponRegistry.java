package brcomkassin.dungeonWeapons.registry;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.ability.utils.AvailableAbilities;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.data.WeaponData;
import brcomkassin.dungeonWeapons.weapon.item.factory.WeaponFactory;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.checkerframework.checker.units.qual.C;

import java.util.*;
import java.util.stream.Collectors;

public final class WeaponRegistry {

    private static final Cache<String, WeaponFactory> REGISTERED_WEAPONS = Caffeine.newBuilder().build();

    private WeaponRegistry() {
    }

    public static void register(String name, WeaponFactory factory) {
        String key = name.toLowerCase();
        if (REGISTERED_WEAPONS.asMap().containsKey(key)) {
            throw new IllegalArgumentException("WeaponType '" + name + "' already registered.");
        }
        REGISTERED_WEAPONS.put(key, factory);
    }

    public static Weapon create(String name) {
        WeaponFactory factory = REGISTERED_WEAPONS.getIfPresent(name.toLowerCase());
        if (factory == null) return null;
        return factory.create();
    }

    public static Weapon create(String name, WeaponData data) {

        List<WeaponAbility> availableAbilitiesList = data.getAvailableAbilities().stream()
                .map(AbilityRegistry::getAbility)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());

        Set<WeaponAbility> unlockedAbilities = data.getAbilities().stream()
                .map(AbilityRegistry::getAbility)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());

        WeaponAbility currentAbility = null;
        if (data.getCurrentAbility() != null) {
            currentAbility = AbilityRegistry.getAbility(data.getCurrentAbility()).orElse(null);
        }

        WeaponInfo build = WeaponInfo.builder()
                .displayName(data.getDisplayName())
                .material(data.getMaterial())
                .generic(data.getGenericType())
                .availableAbilities(AvailableAbilities.of(availableAbilitiesList))
                .particleMetadata(data.getParticleMetadata())
                .abilities(unlockedAbilities)
                .currentAbility(currentAbility)
                .id(data.getId())
                .customModelData(data.getCustomModelData())
                .rarity(data.getRarity())
                .damage(data.getDamage())
                .level(data.getLevel())
                .build();

        WeaponFactory factory = REGISTERED_WEAPONS.getIfPresent(name.toLowerCase());
        if (factory == null) return null;
        return factory.create(build);
    }

    public static Set<String> getRegisteredTypes() {
        return Collections.unmodifiableSet(REGISTERED_WEAPONS.asMap().keySet());
    }
}
