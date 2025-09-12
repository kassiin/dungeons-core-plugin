package brcomkassin.dungeonsCrates.crate.utils;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.cache.CrateRegistry;
import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

public final class CratePlayerUtils {

    private CratePlayerUtils() { }

    public static Optional<Crate> getCrateFromHand(Player player, GenericRegistry<String, Crate> registry) {
        if (player == null || registry == null) return Optional.empty();

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType().isAir()) return Optional.empty();

        CustomStack cs = CustomStack.byItemStack(hand);
        if (cs == null) return Optional.empty();

        return Optional.ofNullable(registry.get(cs.getNamespacedID()));
    }

    public static boolean isHoldingCrate(Player player, CrateRegistry registry) {
        return getCrateFromHand(player, registry).isPresent();
    }

}
