package brcomkassin.dungeonWeapons.ability;

import brcomkassin.commons.utils.KCooldownManagerUtils;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class JumpAbility extends WeaponAbility {

    @Override
    public void execute(AbilityContext context) {
        Entity target = context.target();
        Player player = context.player();
        WeaponParticleMetadata particleMetadata = context.weapon().getParticleMetadata();
        Particle.DustOptions dustOptions = new Particle.DustOptions(particleMetadata.getColor(), particleMetadata.getSize());
        target.setVelocity(new Vector(0, 1.1, 0));
        player.setVelocity(new Vector(0, 1, 0));

        new BukkitRunnable() {
            int counter = 0;

            @Override
            public void run() {
                if (counter == 20) {
                    this.cancel();
                    return;
                }
                target.getWorld().spawnParticle(particleMetadata.getType(), target.getLocation(), 1, 0, 0, 0, 0, dustOptions);
                counter++;
            }
        }.runTaskTimer(DungeonWeaponsModule.getPlugin(), 0, 2);
    }

    @Override
    public String getId() {
        return "Jump-Ability";
    }

    @Override
    public String getDisplayName() {
        return "Jump_Ability";
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }

}
