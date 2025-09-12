package brcomkassin.dungeonsCrates.crate.animation;

import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CrateAnimationManager {

    private static final Set<UUID> animatingPlayers = new HashSet<>();

    public static void start(Player player) {
        animatingPlayers.add(player.getUniqueId());
    }

    public static void stop(Player player) {
        animatingPlayers.remove(player.getUniqueId());
        resetGamemode(player);
    }

    public static boolean isAnimating(Player player) {
        return animatingPlayers.contains(player.getUniqueId());
    }

    public static void resetGamemode(Player player) {
        player.setGameMode(org.bukkit.GameMode.SURVIVAL);
    }

    public static void handleQuit(Player player) {
        if (isAnimating(player)) {
            stop(player);
        }
    }

}
