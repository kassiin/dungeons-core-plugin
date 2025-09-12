package brcomkassin.dungeonsEventListening.region.listeners;

import brcomkassin.dungeonsEventListening.region.CachePlayersInRegion;
import brcomkassin.dungeonsEventListening.region.manager.RegionManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class RegionListener implements Listener {
    private final RegionManager regionManager;

    public RegionListener(RegionManager regionManager) {
        this.regionManager = regionManager;
    }

    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        regionManager.checkPlayerRegion(event.getPlayer());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        regionManager.checkPlayerRegion(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        CachePlayersInRegion.removePlayer(event.getPlayer().getUniqueId());
    }

}
