package brcomkassin.dungeonWeapons.weapon.item.factory;

import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.item.DawnLight;

public class DawnLightFactory implements WeaponFactory {
    @Override
    public Weapon create() {
        return new DawnLight();
    }

    @Override
    public Weapon create(WeaponInfo weaponInfo) {
        return new DawnLight(weaponInfo);
    }
}
