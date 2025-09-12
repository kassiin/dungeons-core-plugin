package brcomkassin.dungeonsCrates.crate.listeners;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.crate.Crate;
import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

public class CrateBlockPlaceListener implements Listener {

    private final GenericRegistry<String, Crate> crateRegistry;

    public CrateBlockPlaceListener(GenericRegistry<String, Crate> crateRegistry) {
        this.crateRegistry = crateRegistry;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack itemToPlace = event.getItemInHand();
        if (itemToPlace == null || itemToPlace.getType() == Material.AIR) return;

        CustomStack customStack = CustomStack.byItemStack(itemToPlace);
        if (customStack == null) return;

        Crate crate = crateRegistry.get(customStack.getNamespacedID());
        if (crate == null) return;

        event.setCancelled(true);

    }
}

