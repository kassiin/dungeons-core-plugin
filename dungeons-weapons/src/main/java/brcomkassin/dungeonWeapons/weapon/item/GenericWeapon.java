package brcomkassin.dungeonWeapons.weapon.item;

import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;

import java.util.LinkedHashSet;

public class GenericWeapon extends Weapon {

    public GenericWeapon(WeaponInfo weaponInfo) {
        super(weaponInfo);
    }

    public GenericWeapon(Weapon weapon) {
        super(WeaponInfo.builder()
                .displayName(weapon.getDisplayName())
                .id(weapon.getId())
                .material(weapon.getWeaponItem().getType())
                .generic(weapon.getGenericType())
                .availableAbilities(weapon.getAvailableAbilities().copy())
                .particleMetadata(weapon.getParticleMetadata())
                .abilities(new LinkedHashSet<>(weapon.getAbilities()))
                .currentAbility(weapon.getCurrentAbility())
                .customModelData(weapon.getCustomModelData())
                .rarity(weapon.getRarity())
                .damage(weapon.getDamage())
                .level(weapon.getLevel())
                .build());
    }
}
