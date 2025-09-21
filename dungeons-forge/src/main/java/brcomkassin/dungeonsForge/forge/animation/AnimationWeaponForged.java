package brcomkassin.dungeonsForge.forge.animation;

import brcomkassin.dungeonsForge.DungeonsForgeModule;
import org.bukkit.scheduler.BukkitRunnable;

public class AnimationWeaponForged {

    public void start() {
        new BukkitRunnable() {
            @Override
            public void run() {

            }
        }.runTaskTimer(DungeonsForgeModule.getPlugin(), 1L, 1L);
    }

}
