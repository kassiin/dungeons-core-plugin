package brcomkassin.dungeonsCrates.crate.listeners;

import brcomkassin.dungeonsCrates.crate.utils.DeathBlocker;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class CrateDeathListener implements Listener {

    private final DeathBlocker deathBlocker;

    public CrateDeathListener(DeathBlocker deathBlocker) {
        this.deathBlocker = deathBlocker;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (deathBlocker.isBlocked(event.getPlayer())) {
            event.setCancelled(true);
        }
    }
}
