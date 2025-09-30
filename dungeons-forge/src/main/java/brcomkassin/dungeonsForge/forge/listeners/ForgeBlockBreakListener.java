package brcomkassin.dungeonsForge.forge.listeners;

import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonsForge.forge.Forge;
import brcomkassin.dungeonsForge.forge.facade.ForgeFacade;
import brcomkassin.dungeonsForge.forge.repository.PlayerForgeSessionRegistry;
import brcomkassin.dungeonsForge.forge.service.ForgeService;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.Optional;

public class ForgeBlockBreakListener implements Listener {

    private final ForgeFacade forgeFacade;

    public ForgeBlockBreakListener(ForgeFacade forgeFacade) {
        this.forgeFacade = forgeFacade;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Location location = block.getLocation();
        Player player = event.getPlayer();
        ForgeService service = forgeFacade.getService();

        Optional<Forge> forgeByLocation = service.getForgeByLocation(location);

        if (!player.hasPermission("flare.forge")) {
            event.setCancelled(true);
            return;
        }

        if (forgeByLocation.isPresent()) {
            Forge forge = forgeByLocation.get();
            forgeFacade.removeForge(forge);
            KMessage.Chat.send(player, "&cVocê quebrou a forja!");
            PlayerForgeSessionRegistry.removeSession(player.getUniqueId());
            forgeFacade.getService().getForgetPointLockerRegistry().unregister(location);
            return;
        }

        Optional<Forge> forgeByReferencePoint = service.getForgeByReferencePoint(location);

        forgeByReferencePoint.ifPresent(forge -> {
            forgeFacade.removeReferencePoint(forge, location);
            KMessage.Chat.send(player, "&cVocê removeu um ponto de referência da forja '" + forge.getName() + "'.");
        });
    }
}







