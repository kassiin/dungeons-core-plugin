package brcomkassin.dungeonWeapons.render;

import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public interface WeaponEffectRenderer {

    default void onSwing(Player player, Weapon weapon) {
    }

    default void onHit(Player player, LivingEntity target) {

    }

    default void onAbilityUsed(Player player, WeaponAbility ability) {
    }

    default void onEquip(Player player) {
    }

    default void onIdleTick(Player player) {
    }

    default void onCriticalHit(Player player, LivingEntity target) {
    }


}
