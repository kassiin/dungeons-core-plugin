package brcomkassin.dungeonsForge.forge.events;

import brcomkassin.dungeonsForge.forge.Forge;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ForgeCreationEvent extends ForgeEvent {

    private final Player player;
    private final Forge forge;
    private final ItemStack itemUsed;

    public ForgeCreationEvent(Player player, Forge forge, ItemStack itemUsed) {
        this.player = player;
        this.forge = forge;
        this.itemUsed = itemUsed;
    }

    public Player getPlayer() {
        return player;
    }

    public Forge getForge() {
        return forge;
    }

    public ItemStack getItemUsed() {
        return itemUsed;
    }
}
