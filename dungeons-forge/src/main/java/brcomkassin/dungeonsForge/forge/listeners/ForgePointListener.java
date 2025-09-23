package brcomkassin.dungeonsForge.forge.listeners;

import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonsForge.forge.events.ForgePointAdditionEvent;
import brcomkassin.dungeonsForge.forge.events.ForgePointRemovalEvent;
import brcomkassin.dungeonsForge.forge.facade.ForgeFacade;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ForgePointListener implements Listener {

    private final ForgeFacade forgeFacade;

    public ForgePointListener(ForgeFacade forgeFacade) {
        this.forgeFacade = forgeFacade;
    }

    @EventHandler
    public void onForgePointAddition(ForgePointAdditionEvent event) {
        forgeFacade.addReferencePoint(event.getForge(), event.getPointLocation());
        if (!event.getForge().containsSpaceForPoint()) {
            KMessage.Chat.send(event.getPlayer(), "&aForja completa!");
        } else {
            KMessage.Chat.send(event.getPlayer(), "&aPonto de referência adicionado com sucesso!");
            KMessage.Chat.send(event.getPlayer(), "&aQuantidade de pontos: " + event.getForge().getOccupiedPoints().size());
        }
    }

    @EventHandler
    public void onForgePointRemoval(ForgePointRemovalEvent event) {
        forgeFacade.removeReferencePoint(event.getForge(), event.getPointLocation());
        KMessage.Chat.send(event.getPlayer(), "&aPonto de referência removido com sucesso!");
        KMessage.Chat.send(event.getPlayer(), "&aQuantidade de pontos: " + event.getForge().getOccupiedPoints().size());
    }

}
