package brcomkassin.dungeonsCrates.crate.listeners;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.service.CrateService;
import brcomkassin.dungeonsCrates.crate.utils.CratePlayerUtils;
import brcomkassin.dungeonsCrates.crate.utils.DeathBlocker;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import java.util.Optional;

public class CrateSummonListener implements Listener {

    private final GenericRegistry<String, Crate> crateRegistry;
    private final CrateService crateService;
    private final DeathBlocker deathBlocker;

    public CrateSummonListener(GenericRegistry<String, Crate> crateRegistry, CrateService crateService, DeathBlocker deathBlocker) {
        this.crateRegistry = crateRegistry;
        this.crateService = crateService;
        this.deathBlocker = deathBlocker;
    }

    @EventHandler
    public void onCratePlace(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) return;

        Player player = event.getPlayer();
        Optional<Crate> crateOpt = CratePlayerUtils.getCrateFromHand(player, crateRegistry);
        if (crateOpt.isEmpty()) return;

        Crate crate = crateOpt.get();
        event.setCancelled(true);

        Location spawnLocation = event.getClickedBlock().getLocation();
        crateService.summonCrate(spawnLocation, crate, player.getLocation());

        deathBlocker.block(player, 10);

        player.damage(player.getHealth());
        player.teleport(player.getLocation().add(0, 0.1, 0));

        Bukkit.getScheduler().runTaskLater(DungeonsCratesModule.getPlugin(), () -> {
            player.setHealth(player.getMaxHealth());
        }, 5);
    }

}
