package brcomkassin.dungeonWeapons.weapon.item.factory;

import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.item.MagicWeapon;

public class MagicWeaponFactory implements WeaponFactory {
    @Override
    public Weapon create() {
        return new MagicWeapon();
    }

    @Override
    public Weapon create(WeaponInfo data) {
        return new MagicWeapon(data);
    }
}
