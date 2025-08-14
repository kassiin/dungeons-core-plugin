package brcomkassin.dungeonWeapons.weapon;

import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.ability.utils.AvailableAbilities;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import lombok.Builder;
import lombok.Data;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.UUID;

@Data
@Builder()
public class WeaponInfo {

    private Component displayName;
    private String generic;
    private Material material;
    private WeaponParticleMetadata particleMetadata;
    private AvailableAbilities availableAbilities;
    private int customModelData;
    private boolean isCustomModelItem;
    private Set<WeaponAbility> abilities;
    private WeaponAbility currentAbility;
    private UUID id;
    private double damage;
    @Builder.Default
    private WeaponRarity rarity = WeaponRarity.COMMON;
    @Builder.Default
    private int level = 1;

    @Override
    public String toString() {
        return "WeaponInfo{" +
                "displayName=" + displayName +
                ", generic='" + generic + '\'' +
                ", material=" + material +
                ", particleMetadata=" + particleMetadata +
                ", availableAbilities=" + availableAbilities +
                ", customModelData=" + customModelData +
                ", isCustomModelItem=" + isCustomModelItem +
                ", abilities=" + abilities +
                ", currentAbility=" + currentAbility +
                '}';
    }
}
