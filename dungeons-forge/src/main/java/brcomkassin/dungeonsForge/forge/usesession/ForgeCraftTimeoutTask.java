package brcomkassin.dungeonsForge.forge.usesession;

import brcomkassin.dungeonsForge.forge.animation.WeaponDisplayAnimation;
import brcomkassin.dungeonsForge.forge.facade.ForgeFacade;
import brcomkassin.dungeonsForge.forge.repository.PlayerForgeSessionRegistry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ForgeCraftTimeoutTask implements Runnable {

    private final ForgeCraftSession session;
    private final ForgeFacade forgeFacade;
    private final WeaponDisplayAnimation weaponDisplayAnimation;

    public ForgeCraftTimeoutTask(ForgeCraftSession session, ForgeFacade forgeFacade, WeaponDisplayAnimation weaponDisplayAnimation1) {
        this.session = session;
        this.forgeFacade = forgeFacade;
        this.weaponDisplayAnimation = weaponDisplayAnimation1;
    }

    @Override
    public void run() {
        Player player = Bukkit.getPlayer(session.getPlayerId());

        if (player == null) {
            ForgeUseCooldownRegistry.setCooldown(session.getPlayerId());
            PlayerForgeSessionRegistry.removeSession(session.getPlayerId());
            return;
        }

        if (!session.getPlacedItems().isEmpty()) {
            session.getPlacedItems().forEach((location, itemStack) -> {
                player.getInventory().addItem(itemStack);
                weaponDisplayAnimation.removeDisplay(location.clone().add(0, 0.5, 0));
                forgeFacade.getService().getForgetPointLockerRegistry().unregister(location);
            });
            player.sendMessage("§cTempo da forja expirou! Seus itens foram devolvidos.");
        }
        ForgeUseCooldownRegistry.setCooldown(session.getPlayerId());
        PlayerForgeSessionRegistry.removeSession(session.getPlayerId());
    }

}

