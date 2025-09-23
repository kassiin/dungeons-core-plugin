package brcomkassin.dungeonsForge.forge.listeners;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonsForge.DungeonsForgeModule;
import brcomkassin.dungeonsForge.forge.Forge;
import brcomkassin.dungeonsForge.forge.events.*;
import brcomkassin.dungeonsForge.forge.facade.ForgeFacade;
import brcomkassin.dungeonsForge.forge.repository.PlayerForgeSessionRegistry;
import brcomkassin.dungeonsForge.forge.utils.ForgeItemUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class ForgeInteractionListener implements Listener {

    private final ForgeFacade forgeFacade;
    private final List<UUID> delayClick = new ArrayList<>();

    public ForgeInteractionListener(ForgeFacade forgeFacade) {
        this.forgeFacade = forgeFacade;
    }

    @EventHandler
    public void onPlayerInteractBlock(PlayerInteractEvent event) {
        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null || clickedBlock.getType() == Material.AIR) return;
        if (event.getHand() == EquipmentSlot.OFF_HAND) return;

        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        var blockLocation = clickedBlock.getLocation();
        var itemInMainHand = player.getInventory().getItemInMainHand();
        var service = forgeFacade.getService();

        if (ForgeItemUtils.isActivateForgeItem(itemInMainHand)) {
            String forgeName = ForgeItemUtils.getKeyItem(itemInMainHand, ForgeItemUtils.ACTIVATE_FORGE_ITEM_KEY);
            Bukkit.getPluginManager().callEvent(new ForgeCreationEvent(player, new Forge(forgeName, blockLocation), itemInMainHand));
            return;
        }
        if (ForgeItemUtils.isAForgeConfiguratorItem(itemInMainHand)) {
            String key = ForgeItemUtils.getKeyItem(itemInMainHand, ForgeItemUtils.ACTIVATE_FORGE_CONFIGURATOR_ITEM_KEY);
            if (key.equalsIgnoreCase("default")) {
                service.getForgeByLocation(blockLocation).ifPresent(forge -> {
                    Bukkit.getPluginManager().callEvent(new ForgeConfiguratorActivateEvent(player, itemInMainHand, forge));
                });
                return;
            }
            if (service.blockIsInAForge(blockLocation)) {
                KMessage.Chat.send(player, "&cEsse bloco é uma forja e não pode ser usado como ponto de referência!");
                return;
            }

            if (delayClick.contains(playerId)) {
                player.sendMessage("&cAguarde 2 segundos para interagir com a forja!");
                return;
            }

            delayClick.add(playerId);
            Bukkit.getScheduler().runTaskLater(DungeonsForgeModule.getPlugin(), () -> delayClick.remove(playerId), 40);

            Optional<Forge> forgeByReferencePointCheck = service.getForgeByReferencePoint(blockLocation);
            if (forgeByReferencePointCheck.isPresent()) {
                Forge forge = forgeByReferencePointCheck.get();
                Optional<Location> point = forge.getPoint(blockLocation);
                point.ifPresent(location -> Bukkit.getPluginManager().callEvent(new ForgePointRemovalEvent(player, forge, location)));
            } else {
                service.getForgeByName(key).ifPresent(forge -> {

                    KColoredLogger.info("Pontos: " + forge.getOccupiedPoints().size());

                    if (!forge.containsSpaceForPoint()) {
                        KMessage.Chat.send(player, "&cA forja já está completa!");
                        return;
                    }
                    Bukkit.getPluginManager().callEvent(new ForgePointAdditionEvent(player, forge, blockLocation));
                });
            }
            return;
        }

        Optional<Forge> forgeByReferencePoint = service.getForgeByReferencePoint(blockLocation);

        if (forgeByReferencePoint.isPresent()) {

            UUID currentForgeUser = service.getForgetPointLockerRegistry().get(blockLocation);

            if (currentForgeUser != null && !currentForgeUser.equals(playerId)) {
                KMessage.Chat.send(player, "&cEsse ponto já está sendo usado por outro jogador!");
                return;
            }
            if (itemInMainHand.isEmpty() || WeaponManager.of(DungeonWeaponsModule.getPlugin()).getWeapon(itemInMainHand) == null) {
                PlayerForgeSessionRegistry.getSession(playerId).ifPresent(forgeCraftSession -> {

                    Map<Location, ItemStack> points = forgeCraftSession.getPlacedItems();
                    if (points.containsKey(blockLocation)) {
                        ItemStack weaponInPoint = points.get(blockLocation);
                        Weapon weapon = WeaponManager.of(DungeonWeaponsModule.getPlugin()).getWeapon(weaponInPoint);
                        if (weapon == null) return;
                        Bukkit.getPluginManager().callEvent(new WeaponRemovalEvent(player, forgeByReferencePoint.get(), blockLocation, weapon));
                    }
                });
                return;
            }
        }

        Weapon weapon = WeaponManager.of(DungeonWeaponsModule.getPlugin()).getWeapon(itemInMainHand);
        if (weapon != null) {
            forgeFacade.getService().getForgeByReferencePoint(blockLocation).ifPresent(forge -> {
                UUID currentForgeUser = service.getForgetPointLockerRegistry().get(blockLocation);
                if (currentForgeUser != null) {
                    KMessage.Chat.send(player, "&cEsse ponto já está sendo usado por outro jogador!");
                    return;
                }
                Bukkit.getPluginManager().callEvent(new WeaponPlacementEvent(player, forge, blockLocation, weapon));
            });
        }
    }

}