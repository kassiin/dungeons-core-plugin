package brcomkassin.dungeonWeapons.weapon.item.factory;

import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.item.BigBertha;

public class BigBerthaFactory implements WeaponFactory {
    @Override
    public Weapon create() {
        return new BigBertha();
    }

    @Override
    public Weapon create(WeaponInfo weaponInfo) {
        return new BigBertha(weaponInfo);
    }
}
