package brcomkassin.dungeonsCrates.crate.listeners;

import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.events.CrateOpenEvent;
import brcomkassin.dungeonsCrates.crate.rewards.CrateRewardChance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class CrateOpenListener implements Listener {

    @EventHandler
    public void onCrateOpen(CrateOpenEvent event) {
        CrateRewardChance rewardChance = event.getRewardChance();
        Player player = event.getPlayer();
        Crate crate = event.getCrate();

    }

}
