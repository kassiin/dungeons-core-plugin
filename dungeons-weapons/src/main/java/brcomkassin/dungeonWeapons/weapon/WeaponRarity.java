package brcomkassin.dungeonWeapons.weapon;

import lombok.Getter;

@Getter
public enum WeaponRarity {
    COMMON(1.02),
    UNCOMMON(1.5),
    RARE(1.10),
    EPIC(1.15),
    MYTHIC(1.20),
    LEGENDARY(1.28);

    private final double multiplier;

    WeaponRarity(double multiplier) {
        this.multiplier = multiplier;
    }

}
