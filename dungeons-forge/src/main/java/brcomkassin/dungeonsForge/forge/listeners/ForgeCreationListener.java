package brcomkassin.dungeonsForge.forge.listeners;

import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonsForge.forge.events.ForgeCreationEvent;
import brcomkassin.dungeonsForge.forge.facade.ForgeFacade;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ForgeCreationListener implements Listener {

    private final ForgeFacade forgeFacade;

    public ForgeCreationListener(ForgeFacade forgeFacade) {
        this.forgeFacade = forgeFacade;
    }

    @EventHandler
    public void onForgeCreation(ForgeCreationEvent event) {
        if (!event.getPlayer().hasPermission("flare.forge")) return;
        if (forgeFacade.getService().hasAForgeInThisLocation(event.getForge().getLocation())) {
            KMessage.Chat.send(event.getPlayer(), "&cJá existe uma forja nessa região!");
        } else {
            forgeFacade.createForge(event.getForge());
            event.getPlayer().getInventory().removeItem(event.getItemUsed());
            KMessage.Chat.send(event.getPlayer(), "&aForja criada com sucesso!");
        }
    }
}