package brcomkassin.dungeonsForge.forge.usesession;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class ForgeCraftSession {

    @Getter
    private final UUID playerId;
    @Getter
    private final Map<Location, ItemStack> placedItems = new HashMap<>();
    @Setter
    private BukkitTask timeoutTask;

    public ForgeCraftSession(UUID playerId) {
        this.playerId = playerId;
    }

    public void addItem(Location location, ItemStack item) {
        placedItems.put(location, item);
    }

    public void removeItem(Location location) {
        placedItems.remove(location);
    }

    public void cancelTimeoutIfEmpty() {
        if (placedItems.isEmpty() && timeoutTask != null) {
            timeoutTask.cancel();
            timeoutTask = null;
        }
    }
}
