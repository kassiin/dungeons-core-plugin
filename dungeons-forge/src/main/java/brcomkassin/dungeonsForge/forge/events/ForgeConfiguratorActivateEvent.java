package brcomkassin.dungeonsForge.forge.events;

import brcomkassin.dungeonsForge.forge.Forge;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ForgeConfiguratorActivateEvent extends ForgeEvent {

    private final Player player;
    private final ItemStack configuratorItem;
    private final Forge forge;

    public ForgeConfiguratorActivateEvent(Player player, ItemStack configuratorItem, Forge forge) {
        this.player = player;
        this.configuratorItem = configuratorItem;
        this.forge = forge;
    }

    public Player getPlayer() {
        return player;
    }

    public ItemStack getConfiguratorItem() {
        return configuratorItem;
    }

    public Forge getForge() {
        return forge;
    }

}
