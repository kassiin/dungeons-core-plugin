package brcomkassin.dungeonsForge.forge.listeners;

import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonsForge.forge.events.ForgeConfiguratorActivateEvent;
import brcomkassin.dungeonsForge.forge.utils.ForgeItemUtils;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

public class ForgeConfiguratorListener implements Listener {

    @EventHandler
    public void onConfiguratorActivate(ForgeConfiguratorActivateEvent event) {
        if (!event.getPlayer().hasPermission("flare.forge")) return;

        ItemStack configuratorItem = ForgeItemUtils.setAForgeConfiguratorItem(event.getConfiguratorItem(),
                event.getForge().getName());
        event.getPlayer().getInventory().removeItem(event.getConfiguratorItem());
        event.getPlayer().getInventory().addItem(configuratorItem);
        KMessage.Chat.send(event.getPlayer(), "&aConfigurador de forja ativado!", "&eAgora você pode clicar em um bloco para adicionar um ponto de referência");
    }
}
