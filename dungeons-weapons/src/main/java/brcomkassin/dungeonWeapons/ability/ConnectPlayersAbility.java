package brcomkassin.dungeonWeapons.ability;

import brcomkassin.commons.utils.KTargetingUtils;
import brcomkassin.commons.utils.KTrigUtils;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Optional;

public class ConnectPlayersAbility extends WeaponAbility {

    @Override
    public void execute(AbilityContext context) {
        Player player = context.player();
        WeaponParticleMetadata particleMetadata = context.weapon().getParticleMetadata();

        Optional<LivingEntity> bestTargetInCone = KTargetingUtils.findBestTargetInCone(player, 25, 30.0);

        if (bestTargetInCone.isEmpty()) return;

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                LivingEntity target = bestTargetInCone.orElse(null);
                if (ticks >= 20 * 25 || player.isDead() || target.isDead() || target == null) {
                    cancel();
                    return;
                }
                KTrigUtils.drawParticleLine(player, target, new Particle.DustOptions(particleMetadata.getColor(),
                        particleMetadata.getSize()), 0.5);
                ticks++;
            }
        }.runTaskTimer(DungeonWeaponsModule.getPlugin(), 0, 2);
    }

    @Override
    public String getId() {
        return "Connect-Players";
    }

    @Override
    public String getDisplayName() {
        return "Connect_Players";
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }

}
