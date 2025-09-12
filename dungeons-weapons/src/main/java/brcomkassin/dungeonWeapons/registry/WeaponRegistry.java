package brcomkassin.dungeonWeapons.registry;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KPDCUtil;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.ability.utils.AvailableAbilities;
import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.data.WeaponData;
import brcomkassin.dungeonWeapons.weapon.data.WeaponSerializer;
import brcomkassin.dungeonWeapons.weapon.item.GenericWeapon;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class WeaponRegistry {

    private static final Cache<String, Weapon> REGISTERED_WEAPONS = Caffeine.newBuilder().build();

    private WeaponRegistry() {
    }

    public static void register(String name, Weapon factory) {
        String key = name.toLowerCase();
        if (REGISTERED_WEAPONS.asMap().containsKey(key)) {
            throw new IllegalArgumentException("WeaponType '" + name + "' already registered.");
        }
        REGISTERED_WEAPONS.put(key, factory);
    }

    public static Weapon create(String name) {
        Weapon present = REGISTERED_WEAPONS.getIfPresent(name.toLowerCase());
        if (present == null) throw new IllegalArgumentException("WeaponType '" + name + "' not registered.");
        return new GenericWeapon(present);
    }

    public static Weapon create(WeaponData data) {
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

        // KColoredLogger.info("Weapon created: " + build);
        return new GenericWeapon(build);
    }

    public static void clear() {
        REGISTERED_WEAPONS.invalidateAll();
    }

    public static Set<String> getRegisteredTypes() {
        return Collections.unmodifiableSet(REGISTERED_WEAPONS.asMap().keySet());
    }
}
