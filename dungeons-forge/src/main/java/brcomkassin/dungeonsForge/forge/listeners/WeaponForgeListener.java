package brcomkassin.dungeonsForge.forge.listeners;

import brcomkassin.commons.utils.ComponentUtility;
import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonsForge.DungeonsForgeModule;
import brcomkassin.dungeonsForge.forge.animation.ForgeCraftEffect;
import brcomkassin.dungeonsForge.forge.animation.WeaponDisplayAnimation;
import brcomkassin.dungeonsForge.forge.events.WeaponPlacementEvent;
import brcomkassin.dungeonsForge.forge.events.WeaponRemovalEvent;
import brcomkassin.dungeonsForge.forge.facade.ForgeFacade;
import brcomkassin.dungeonsForge.forge.recipe.ForgeRecipeRegistry;
import brcomkassin.dungeonsForge.forge.repository.PlayerForgeSessionRegistry;
import brcomkassin.dungeonsForge.forge.usesession.ForgeCraftSession;
import brcomkassin.dungeonsForge.forge.usesession.ForgeCraftTimeoutTask;
import brcomkassin.dungeonsForge.forge.usesession.ForgeUseCooldownRegistry;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.function.Consumer;

public class WeaponForgeListener implements Listener {

    private final WeaponDisplayAnimation weaponDisplayAnimation;
    private final ForgeFacade forgeFacade;
    private final ForgeRecipeRegistry forgeRecipeRegistry;
    private final TranslatorAPI translator = DungeonsForgeModule.getTranslator();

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
            KMessage.Chat.send(player, ComponentUtility.formatName(
                    translator.getMessage(player, "forge-messages.cooldown")
            ));
            return;
        }

        ForgeCraftSession session = PlayerForgeSessionRegistry.getSession(playerId)
                .orElseGet(() -> {
                    ForgeCraftSession newSession = new ForgeCraftSession(playerId);
                    PlayerForgeSessionRegistry.registerSession(playerId, newSession);

                    Bukkit.getScheduler().runTaskLater(DungeonsForgeModule.getPlugin(),
                            new ForgeCraftTimeoutTask(newSession, forgeFacade, weaponDisplayAnimation), 20 * 10L);
                    return newSession;
                });

        session.addItem(pointLocation, weapon.getWeaponItem());

        forgeFacade.getService().getForgetPointLockerRegistry().register(pointLocation, playerId);

        player.getInventory().removeItem(weapon.getWeaponItem());
        player.getInventory().setItemInMainHand(ItemStack.of(Material.AIR));

        KMessage.Chat.send(player, ComponentUtility.parsePlaceholders(
                translator.getMessage(player, "forge-messages.item-placed"),
                Map.of("weapon", weapon.getDisplayName()))
        );

        weaponDisplayAnimation.animateAndPointToCenter(
                pointLocation.clone().add(0, 0.5, 0),
                event.getForge(),
                weapon
        );

        if (session.getPlacedItems().size() == 4) {
            Map<Integer, String> placedIds = new HashMap<>();
            int idx = 1;

            for (ItemStack stack : session.getPlacedItems().values()) {
                String id = itemIdentifier(stack);
                if (id != null) placedIds.put(idx++, id);
            }

            forgeRecipeRegistry.findMatch(placedIds).ifPresent(recipe -> {

                List<Location> snapshotKeys = new ArrayList<>(session.getPlacedItems().keySet());

                session.getPlacedItems().clear();
                session.cancelTimeoutIfEmpty();
                PlayerForgeSessionRegistry.removeSession(playerId);

                List<ItemDisplay> weaponDisplays = weaponDisplayAnimation.getDisplayByForge(event.getForge());

                Weapon result = forgeRecipeRegistry.resolveResult(recipe, this::resolveWeaponItem);

                List<Consumer<Location>> onDisplayRemove = snapshotKeys.stream()
                        .map(location -> (Consumer<Location>) loc -> {
                            weaponDisplayAnimation.removeDisplay(location.clone().add(0, 0.5, 0));
                            forgeFacade.getService().getForgetPointLockerRegistry().unregister(location);
                        }).toList();

                new ForgeCraftEffect(DungeonsForgeModule.getPlugin())
                        .playCraftEffect(player,
                                weaponDisplays,
                                event.getForge().getLocation().clone().add(0.5, 0.5, 0.5),
                                result,
                                weapon.getParticleMetadata(),
                                onDisplayRemove
                        );

                for (Location loc : snapshotKeys) {
                    loc.getWorld().strikeLightning(loc);
                }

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
            KMessage.Chat.send(player, ComponentUtility.formatName(
                    translator.getMessage(player, "forge-messages.item-removed")
            ));
            weaponDisplayAnimation.removeDisplay(pointLocation.clone().add(0, 0.5, 0));
        });

    }

    private String itemIdentifier(ItemStack item) {
        Weapon weapon = WeaponManager.of(DungeonWeaponsModule.getPlugin()).getWeapon(item);
        return (weapon != null) ? weapon.getGenericType() : null;
    }

    private Weapon resolveWeaponItem(String id) {
        return WeaponManager.of(DungeonWeaponsModule.getPlugin()).getWeapon(id);
    }

}