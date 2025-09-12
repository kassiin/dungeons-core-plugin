package brcomkassin.dungeonsCrates.crate.utils;

import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DeathBlocker {
    private final Set<UUID> blocked = ConcurrentHashMap.newKeySet();

    public void block(Player player, long ticks) {
        blocked.add(player.getUniqueId());
        Bukkit.getScheduler().runTaskLater(DungeonsCratesModule.getPlugin(), () ->
                blocked.remove(player.getUniqueId()), ticks);
    }

    public boolean isBlocked(Player player) {
        return blocked.contains(player.getUniqueId());
    }

}

