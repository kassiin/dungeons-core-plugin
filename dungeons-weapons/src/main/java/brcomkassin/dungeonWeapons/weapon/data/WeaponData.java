package brcomkassin.dungeonWeapons.weapon.data;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponRarity;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class WeaponData {
    private UUID id;
    private Component displayName;
    private String genericType;
    private List<String> abilities;
    private String currentAbility;
    private List<String> availableAbilities;
    private WeaponParticleMetadata particleMetadata;
    private Material material;
    //private boolean isCustomModelItem;
    private int customModelData;
    private WeaponRarity rarity;
    private double damage;
    private int level;

    public WeaponData(Weapon weapon) {
        this.id = weapon.getId();
        this.material = weapon.getWeaponItem().getType();
        this.displayName = weapon.getDisplayName();
        this.genericType = weapon.getGenericType();
        this.abilities = weapon.getAbilities().stream().map(WeaponAbility::getDisplayName)
                .toList();
        this.currentAbility = weapon.getCurrentAbility() != null ? weapon.getCurrentAbility().getDisplayName() : null;
        this.availableAbilities = weapon.getAvailableAbilities().getAbilities().stream().map(WeaponAbility::getDisplayName).toList();
        this.particleMetadata = weapon.getParticleMetadata();
        this.customModelData = weapon.getCustomModelData();
        this.rarity = weapon.getRarity();
        this.damage = weapon.getDamageWithMultiplier();
        this.level = weapon.getLevel();

        //KColoredLogger.info("WeaponData id : " + id);
    }

    @Override
    public String toString() {
        return "WeaponData{" +
                "id=" + id +
                ", displayName=" + displayName +
                ", material=" + material +
                ", particleMetadata=" + particleMetadata +
                ", availableAbilities=" + availableAbilities +
                ", customModelData=" + customModelData +
                ", abilities=" + abilities +
                ", currentAbility=" + currentAbility +
                ", rarity=" + rarity +
                ", damage=" + damage +
                ", level=" + level +
                '}';
    }

}