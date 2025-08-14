package brcomkassin.dungeonWeapons.weapon.data;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonWeapons.ability.utils.AvailableAbilities;
import brcomkassin.dungeonWeapons.registry.AbilityRegistry;
import brcomkassin.dungeonWeapons.weapon.Weapon;

import java.util.Optional;
import java.util.stream.Collectors;

public class WeaponInstance extends Weapon {

    public WeaponInstance(WeaponData data) {
        super(
                data.getDisplayName(),
                data.getGenericType(),
                data.getMaterial(),
                data.getParticleMetadata(),
                AvailableAbilities.of(
                        data.getAvailableAbilities().stream()
                                .map(AbilityRegistry::getAbility)
                                .filter(Optional::isPresent)
                                .map(Optional::get)
                                .collect(Collectors.toSet())),
                data.getRarity(),
                data.getDamage());

        this.abilities = data.getAbilities().stream()
                .map(AbilityRegistry::getAbility)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());

        //     KColoredLogger.info("abilities: " + this.abilities);

        this.id = data.getId();
        this.customModelData = data.getCustomModelData();
        this.damage = data.getDamage();
        this.level = data.getLevel();
        this.rarity = data.getRarity();

        if (data.getCurrentAbility() != null) {
            this.currentAbility = AbilityRegistry.getAbility(data.getCurrentAbility()).orElse(null);
        }

     //   KColoredLogger.info("data weaponINSTANCE: " + data);

        //  KColoredLogger.info("currentAbility: " + this.currentAbility);
    }

}
