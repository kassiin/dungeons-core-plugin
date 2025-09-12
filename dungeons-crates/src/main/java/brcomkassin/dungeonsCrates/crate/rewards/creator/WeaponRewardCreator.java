package brcomkassin.dungeonsCrates.crate.rewards.creator;

import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.rarity.RewardRarity;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import brcomkassin.dungeonsCrates.crate.rewards.types.WeaponReward;
import org.bukkit.configuration.ConfigurationSection;

public class WeaponRewardCreator implements IRewardCreator {

    @Override
    public Reward create(String id, RewardRarity rarity, ConfigurationSection section) {
        String weaponId = section.getString("weaponId");

        if (weaponId == null) throw new IllegalArgumentException("Recompensa WEAPON precisa ter 'weaponId'");

        Weapon weapon = WeaponManager.of(DungeonsCratesModule.getPlugin()).getWeapon(weaponId);

        if (weapon == null) throw new IllegalArgumentException("Arma não encontrada: " + weaponId);

        return new WeaponReward(id, rarity, weapon.getGenericType(), weapon.getWeaponItem(), weaponId);
    }

}
