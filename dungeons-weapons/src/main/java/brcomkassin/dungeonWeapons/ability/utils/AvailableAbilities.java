package brcomkassin.dungeonWeapons.ability.utils;

import brcomkassin.dungeonWeapons.ability.WeaponAbility;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Collectors;


public class AvailableAbilities {

    private final Set<WeaponAbility> abilities = new CopyOnWriteArraySet<>();

    private AvailableAbilities(Collection<WeaponAbility> weaponAbilities) {
        if (weaponAbilities != null) {
            this.abilities.addAll(weaponAbilities);
        }
    }

    public AvailableAbilities copy() {
        return new AvailableAbilities(new HashSet<>(this.abilities));
    }

    @SafeVarargs
    public static AvailableAbilities of(Optional<WeaponAbility>... weaponAbilities) {
        return new AvailableAbilities(Arrays.stream(weaponAbilities)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet()));
    }

    public static AvailableAbilities empty() {
        return new AvailableAbilities(Collections.emptySet());
    }

    public static AvailableAbilities of(Collection<WeaponAbility> weaponAbilities) {
        return new AvailableAbilities(weaponAbilities);
    }

    public Set<WeaponAbility> getAbilities() {
        return this.abilities;
    }

    public void addAbility(WeaponAbility ability) {
        abilities.add(ability);
    }

    public void removeAbility(WeaponAbility ability) {
        abilities.remove(ability);
    }

    public boolean containsAbility(WeaponAbility ability) {
        return abilities.contains(ability);
    }
}
