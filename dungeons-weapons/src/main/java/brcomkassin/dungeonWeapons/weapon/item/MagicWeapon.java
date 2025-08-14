package brcomkassin.dungeonWeapons.weapon.item;

import brcomkassin.commons.utils.KGradient;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.WeaponRarity;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import org.bukkit.Material;

public class MagicWeapon extends Weapon {

    public MagicWeapon(WeaponInfo weaponInfo) {
        super(weaponInfo);
    }

    public MagicWeapon() {
        super(WeaponInfo.builder()
                .displayName(
                        KGradient.apply("ᴍᴀɢɪᴄ", KGradient.Pinks.AETHER.start(), KGradient.Pinks.AETHER.end(), false))
                .material(Material.NETHERITE_SWORD)
                .generic("magic")
                .customModelData(5320)
                .particleMetadata(
                        WeaponParticleMetadata.Builder.of()
                                .color(255, 122, 122)
                                .size(4)
                                .build())
                .damage(45)
                .rarity(WeaponRarity.LEGENDARY)
                .build()
        );
    }
}
