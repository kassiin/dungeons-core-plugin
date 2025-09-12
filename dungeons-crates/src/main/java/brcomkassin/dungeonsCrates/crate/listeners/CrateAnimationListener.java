package brcomkassin.dungeonsCrates.crate.listeners;

import brcomkassin.dungeonsCrates.crate.animation.CrateAnimationManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class CrateAnimationListener implements Listener {

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (CrateAnimationManager.isAnimating(player)) {
            CrateAnimationManager.handleQuit(player);
        }
    }

}

