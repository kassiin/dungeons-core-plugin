package brcomkassin.dungeonWeapons.weapon.item;

import brcomkassin.commons.utils.KGradient;
import brcomkassin.dungeonWeapons.ability.utils.AbilitiesName;
import brcomkassin.dungeonWeapons.ability.utils.AvailableAbilities;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.WeaponRarity;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;

public class DawnLight extends Weapon {

    public DawnLight(WeaponInfo info) {
        super(info);
    }

    public DawnLight() {
        super(WeaponInfo.builder()
                .displayName(
                        KGradient.apply("Dawn Light", KGradient.Reds.FIRE.start(), KGradient.Reds.CRIMSON.end(), true)
                                .decoration(TextDecoration.BOLD, true))
                .material(Material.NETHERITE_SWORD)
                .generic("dawn_light")
                .availableAbilities(
                        AvailableAbilities.of(AbilitiesName.METEOR_FALL, AbilitiesName.JUMP,
                                AbilitiesName.REPULSION_WAVE, AbilitiesName.CONNECT_PLAYERS)
                )
                .particleMetadata(
                        WeaponParticleMetadata.Builder.of()
                                .color(255, 122, 122)
                                .size(4)
                                .build())
                .isCustomModelItem(true)
                .damage(30)
                .rarity(WeaponRarity.RARE)
                .build());
    }
}
