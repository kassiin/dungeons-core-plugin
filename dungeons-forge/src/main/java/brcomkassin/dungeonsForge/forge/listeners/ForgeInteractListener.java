package brcomkassin.dungeonsForge.forge.listeners;

import brcomkassin.dungeonsForge.forge.service.ForgeService;
import brcomkassin.dungeonsForge.forge.utils.ForgeEntityUtils;
import brcomkassin.dungeonsForge.forge.utils.ForgeItemUtils;
import lombok.Data;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;

@Data
public class ForgeInteractListener implements Listener {

    private final ForgeService forgeService;

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Entity rightClicked = event.getRightClicked();

        boolean isForge = ForgeEntityUtils.isForge(rightClicked);

        if (isForge) {
            Player player = event.getPlayer();
            String forgePDC = ForgeEntityUtils.getForgePDC(rightClicked);
            if (forgePDC == null) return;

            forgeService.getForge(forgePDC).ifPresent(forge -> {
                player.sendMessage("Voce clicou em uma forja");

                ItemStack itemInMainHand = player.getInventory().getItemInMainHand();

                if (itemInMainHand.isEmpty()) return;

                if (!ForgeItemUtils.isAForgeConfiguratorItem(itemInMainHand)) return;

                Location[] points = forge.getPoints();

                Arrays.stream(points).forEach(point -> {

                });

            });
        }
    }

}