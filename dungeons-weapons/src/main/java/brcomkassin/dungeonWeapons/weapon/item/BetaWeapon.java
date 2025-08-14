package brcomkassin.dungeonWeapons.weapon.item;

import brcomkassin.commons.utils.KGradient;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.ability.utils.AbilitiesName;
import brcomkassin.dungeonWeapons.ability.utils.AvailableAbilities;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.WeaponRarity;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import brcomkassin.dungeonsVisualEffectsLib.modelengine.ModelEngineHandler;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class BetaWeapon extends Weapon {

    public BetaWeapon(WeaponInfo weaponInfo) {
        super(weaponInfo);
    }

    public BetaWeapon() {
        super(WeaponInfo.builder()
                .displayName(
                        KGradient.apply("Beta", KGradient.PurplesAndMagenta.ELDRITCH.start(),
                                KGradient.BluesAndCyans.DEEP_SEA.end(), true))
                .material(Material.STONE_SWORD)
                .generic("beta")
                .customModelData(2086)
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

    @Override
    public void onHit(Player player, LivingEntity target) {
        Location spawnLocation = target.getLocation().clone().add(0, 1, 0);
        spawnLocation.setYaw(player.getLocation().getYaw());
        spawnLocation.setPitch(player.getLocation().getPitch());

        Vector direction = player.getLocation().toVector().subtract(spawnLocation.toVector()).normalize();
        spawnLocation.add(direction.multiply(0.5));

        VisualEffectScheduler.schedule(1)
                .then(ctx -> {
                    ModelEngineHandler.playAnimation(plugin, spawnLocation,
                            AnimationInfo.builder()
                                    .modelId("thunder_slash_1")
                                    .animationId("skill")
                                    .removeAfterTicks(10)
                                    .speed(1.2)
                                    .scale(0.5)
                                    .build());
                })
                .run();
    }

}
