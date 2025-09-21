package brcomkassin.dungeonsForge.forge.listeners;

import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonsForge.DungeonsForgeModule;
import brcomkassin.dungeonsForge.forge.animation.WeaponDisplayAnimation;
import brcomkassin.dungeonsForge.forge.events.WeaponPlacementEvent;
import brcomkassin.dungeonsForge.forge.events.WeaponRemovalEvent;
import brcomkassin.dungeonsForge.forge.facade.ForgeFacade;
import brcomkassin.dungeonsForge.forge.recipe.ForgeRecipeRegistry;
import brcomkassin.dungeonsForge.forge.repository.PlayerForgeSessionRegistry;
import brcomkassin.dungeonsForge.forge.usesession.ForgeCraftSession;
import brcomkassin.dungeonsForge.forge.usesession.ForgeCraftTimeoutTask;
import brcomkassin.dungeonsForge.forge.usesession.ForgeUseCooldownRegistry;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class WeaponForgeListener implements Listener {

    private final WeaponDisplayAnimation weaponDisplayAnimation;
    private final ForgeFacade forgeFacade;
    private final ForgeRecipeRegistry forgeRecipeRegistry;

    public WeaponForgeListener(WeaponDisplayAnimation weaponDisplayAnimation,
                               ForgeFacade forgeFacade,
                               ForgeRecipeRegistry forgeRecipeRegistry) {
        this.weaponDisplayAnimation = weaponDisplayAnimation;
        this.forgeFacade = forgeFacade;
        this.forgeRecipeRegistry = forgeRecipeRegistry;
    }

    @EventHandler
    public void onWeaponPlacement(WeaponPlacementEvent event) {
        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        var pointLocation = event.getPointLocation();
        var weapon = event.getWeapon();

        if (ForgeUseCooldownRegistry.isOnCooldown(playerId)) {
            KMessage.Chat.send(player, "&cVocê precisa esperar antes de usar a forja novamente!");
            return;
        }

        ForgeCraftSession session = PlayerForgeSessionRegistry.getSession(playerId)
                .orElseGet(() -> {
                    ForgeCraftSession newSession = new ForgeCraftSession(playerId);
                    PlayerForgeSessionRegistry.registerSession(playerId, newSession);

                    Bukkit.getScheduler().runTaskLater(DungeonsForgeModule.getPlugin(),
                            new ForgeCraftTimeoutTask(newSession, forgeFacade, weaponDisplayAnimation), 20 * 10L);

                    KMessage.Chat.send(player, "&aVocê entrou em uma sessão de forja!");
                    return newSession;
                });

        session.addItem(pointLocation, weapon.getWeaponItem());

        forgeFacade.getService().getForgetPointLockerRegistry().register(pointLocation, playerId);

        player.getInventory().removeItem(weapon.getWeaponItem());
        player.getInventory().setItemInMainHand(ItemStack.of(Material.AIR));
        KMessage.Chat.send(player, "&aVocê colocou a weapon na forja!");

        weaponDisplayAnimation.animateAndPointToCenter(
                pointLocation.clone().add(0, 0.5, 0),
                event.getForge().getLocation(),
                weapon
        );

        if (session.getPlacedItems().size() == 4) {
            Map<Integer, String> placedIds = new HashMap<>();
            int idx = 1;

            for (ItemStack stack : session.getPlacedItems().values()) {
                String id = itemIdentifier(stack);
                if (id != null) placedIds.put(idx++, id);
            }

            placedIds.forEach((key, value) ->
                    KMessage.Chat.send(player, "&aPonto " + key + ": " + value));

            forgeRecipeRegistry.findMatch(placedIds)
                    .ifPresent(recipe -> {

                        session.getPlacedItems().forEach((location, itemStack) -> {
                            weaponDisplayAnimation.removeDisplay(location.clone().add(0, 0.5, 0));
                            forgeFacade.getService().getForgetPointLockerRegistry().unregister(location);
                            session.removeItem(location);
                            session.cancelTimeoutIfEmpty();
                        });

                        PlayerForgeSessionRegistry.removeSession(playerId);

                        ItemStack result = forgeRecipeRegistry.resolveResult(recipe, this::resolveWeaponItem);
                        player.getInventory().addItem(result);
                        KMessage.Chat.send(player, "&6Receita concluída! Você criou: " + recipe.getResultKey());

                        session.getPlacedItems().keySet()
                                .forEach(location -> location.getWorld().strikeLightning(location));
                    });
        }
    }

    @EventHandler
    public void onWeaponRemoval(WeaponRemovalEvent event) {
        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        var pointLocation = event.getPointLocation();

        PlayerForgeSessionRegistry.getSession(playerId).ifPresent(session -> {
            session.removeItem(pointLocation);
            session.cancelTimeoutIfEmpty();

            forgeFacade.getService().getForgetPointLockerRegistry().unregister(pointLocation);
            player.getInventory().addItem(event.getWeapon().getWeaponItem());
            KMessage.Chat.send(player, "&aVocê retirou a weapon do ponto de referência!");
            weaponDisplayAnimation.removeDisplay(pointLocation.clone().add(0, 0.5, 0));
        });

    }

    private String itemIdentifier(ItemStack item) {
        Weapon weapon = WeaponManager.of(DungeonWeaponsModule.getPlugin()).getWeapon(item);
        return (weapon != null) ? weapon.getGenericType() : null;
    }

    private ItemStack resolveWeaponItem(String id) {
        Weapon weapon = WeaponManager.of(DungeonWeaponsModule.getPlugin()).getWeapon(id);
        return (weapon != null) ? weapon.getWeaponItem().clone() : ItemStack.of(Material.AIR);
    }
}