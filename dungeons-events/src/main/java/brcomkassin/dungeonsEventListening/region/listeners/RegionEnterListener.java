package brcomkassin.dungeonsEventListening.region.listeners;

import brcomkassin.dungeonsEventListening.region.WeatherPacketSender;
import brcomkassin.dungeonsEventListening.region.events.RegionEnterEvent;
import brcomkassin.dungeonsEventListening.region.manager.RegionManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class RegionEnterListener implements Listener {

    private final RegionManager regionManager;

    public RegionEnterListener(RegionManager regionManager) {
        this.regionManager = regionManager;
    }

    @EventHandler
    public void onRegionEnter(RegionEnterEvent event) {
        Player player = event.getPlayer();
        player.sendMessage("Voce entrou na regiao: " + event.getRegion().getId());

        regionManager.getRegionsAt(player.getLocation()).forEach(region -> {
            player.sendMessage("Voce está dentro da regiao: " + region.getId());
        });

        if (event.getRegion().getId().equalsIgnoreCase("limite")) {
            player.sendMessage("Voce entrou na regiao limite e a tempestade parou");
            WeatherPacketSender.stopRain(player);
            WeatherPacketSender.setTime(player, player.getWorld().getTime());
        }
    }

}
