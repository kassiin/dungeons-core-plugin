package brcomkassin.dungeonsCrates.crate.listeners;

import brcomkassin.commons.utils.KMessage;
import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.cache.CrateRegistry;
import brcomkassin.dungeonsCrates.crate.cache.KeyRegistry;
import brcomkassin.dungeonsCrates.crate.key.KeyItem;
import brcomkassin.dungeonsCrates.crate.service.CrateService;
import brcomkassin.dungeonsCrates.crate.utils.CrateEntityUtils;
import brcomkassin.dungeonsCrates.crate.utils.CrateItemUtils;
import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class CrateInteractListener implements Listener {

    private final GenericRegistry<String, Crate> crateRegistry;
    private final GenericRegistry<String, KeyItem> keyRegistry;
    private final CrateService crateService;

    public CrateInteractListener(GenericRegistry<String, Crate> crateRegistry,
                                 GenericRegistry<String, KeyItem> keyRegistry,
                                 CrateService crateService) {
        this.crateRegistry = crateRegistry;
        this.keyRegistry = keyRegistry;
        this.crateService = crateService;
    }

    @EventHandler
    public void onCrateInteract(PlayerInteractAtEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        Entity entity = event.getRightClicked();
        if (entity instanceof Player) return;

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType().isAir()) return;

        CustomStack customStack = CustomStack.byItemStack(hand);

        if (customStack == null) return;

        KeyItem keyItem = keyRegistry.get(customStack.getNamespacedID());

        if (keyItem == null) {
            KMessage.Chat.send(player, DungeonsCratesModule.getTranslator().getMessage(player, "crate-interact.no-key"));
            return;
        }

        String crateId = CrateItemUtils.extractCrateId(customStack.getItemStack());

        Crate crate = crateRegistry.get(crateId);

        if (!CrateEntityUtils.isCrateEntity(entity, crate)) return;

        if (player.getInventory().firstEmpty() == -1) {
            KMessage.Chat.send(player, DungeonsCratesModule.getTranslator()
                    .getMessage(player, "crate-interact.inventory-full"));
            return;
        }

        crateService.openCrate(player, crate, entity);
    }
}
