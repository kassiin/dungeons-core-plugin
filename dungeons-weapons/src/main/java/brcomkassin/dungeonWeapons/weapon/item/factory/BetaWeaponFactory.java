package brcomkassin.dungeonWeapons.weapon.item.factory;

import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.item.BetaWeapon;

public class BetaWeaponFactory implements WeaponFactory {

    @Override
    public Weapon create() {
        return new BetaWeapon();
    }

    @Override
    public Weapon create(WeaponInfo data) {
        return new BetaWeapon(data);
    }

}
