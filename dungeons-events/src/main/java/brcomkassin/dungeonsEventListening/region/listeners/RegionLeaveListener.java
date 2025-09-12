package brcomkassin.dungeonsEventListening.region.listeners;

import brcomkassin.dungeonsEventListening.DungeonsEventsModule;
import brcomkassin.dungeonsEventListening.region.Region;
import brcomkassin.dungeonsEventListening.region.WeatherPacketSender;
import brcomkassin.dungeonsEventListening.region.events.RegionLeaveEvent;
import brcomkassin.dungeonsEventListening.region.manager.RegionManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.concurrent.atomic.AtomicInteger;

public class RegionLeaveListener implements Listener {

    private final RegionManager regionManager;

    public RegionLeaveListener(RegionManager regionManager) {
        this.regionManager = regionManager;
    }

    @EventHandler
    public void onRegionLeave(RegionLeaveEvent event) {
        Player player = event.getPlayer();
        Region region = event.getRegion();

      //  player.sendMessage("Voce saiu da regiao: " + region.getId());

        regionManager.getRegionsAt(player.getLocation()).forEach(r -> {
          //  player.sendMessage("Voce está dentro da regiao: " + r.getId());
        });

        if (region.getId().equalsIgnoreCase("final")) {
            player.sendMessage("Voce tá saindo da area limite do servidor, retorne imediatamente.");
            return;
        }

        if (region.getId().equalsIgnoreCase("limite")) {
            player.sendMessage("Voce saiu da regiao limite e a tempestade começou");
            WeatherPacketSender.sendRain(player);
            WeatherPacketSender.sendThunder(player);
            WeatherPacketSender.setNight(player);

            AtomicInteger timer = new AtomicInteger(3);

            Bukkit.getScheduler().runTaskTimer(DungeonsEventsModule.getPlugin(), (task) -> {
                if (timer.get() > 0) {
                    player.sendMessage("Você vai ser atingido pela tempestade em: " + timer);
                    timer.getAndDecrement();
                    return;
                }
                for (int i = 0; i <= 10; i++) {
                    player.getWorld().strikeLightning(player.getLocation());
                    player.damage(player.getHealth());
                }
                task.cancel();
            }, 1, 20);
        }
    }

}
