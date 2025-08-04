package brcomkassin.dungeonWeapons.weapon.item.factory;

import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;

public interface WeaponFactory {
    Weapon create();
    Weapon create(WeaponInfo data);
}

