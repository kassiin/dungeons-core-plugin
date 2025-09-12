package brcomkassin.dungeonWeapons.registry;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AbilityRegistry {

    @Getter
    private static final Map<String, WeaponAbility> abilities = new HashMap<>();

    public static void registerAbility(WeaponAbility ability) {
     //   KColoredLogger.info("Registering ability: " + ability.getDisplayName());
        abilities.put(ability.getDisplayName(), ability);
    }

    public static void unregisterAbility(WeaponAbility ability) {
        abilities.remove(ability.getDisplayName());
    }

    public static Optional<WeaponAbility> getAbility(String abilityName) {
        return abilities.get(abilityName) == null ? Optional.empty() : Optional.of(abilities.get(abilityName));
    }

}
