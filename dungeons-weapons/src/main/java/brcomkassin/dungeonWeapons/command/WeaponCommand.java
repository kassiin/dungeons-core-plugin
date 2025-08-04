package brcomkassin.dungeonWeapons.command;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KGradient;
import brcomkassin.dungeonWeapons.DungeonMessages;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.registry.AbilityRegistry;
import brcomkassin.dungeonWeapons.registry.WeaponRegistry;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonstranslator.api.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.AllArgsConstructor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
public class WeaponCommand implements CommandExecutor, TabExecutor {

    private final TranslatorPrefix prefix = DungeonWeaponsModule.getPrefix();
    private JavaPlugin plugin;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando apenas pode ser usado por jogadores.");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).of(prefix)
                    .getMessage(player, "weapon-command.usage")));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give" -> handleGive(player, args);
            case "ability" -> handleAbility(player, args);
            case "spawn" -> {
                if (!player.isOp()) return false;
                final int numberOfEntities = 30;
                final double radius = 5.0;
                final Location centerLocation = player.getLocation();

                for (int i = 0; i < numberOfEntities; i++) {
                    final double angle = 2 * Math.PI * i / numberOfEntities;
                    final double x = centerLocation.getX() + radius * Math.cos(angle);
                    final double z = centerLocation.getZ() + radius * Math.sin(angle);
                    final Location spawnLocation = new Location(player.getWorld(), x, centerLocation.getY(), z);
                    player.getWorld().spawnEntity(spawnLocation.add(0, 1, 0), EntityType.CHICKEN);
                }
            }
            default -> player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(
                    player, "weapon-command.usage")));
        }
        return true;
    }

    private void handleGive(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(
                    player, "weapon-command.usage")));
            return;
        }

        Weapon weapon = WeaponManager.of(plugin).getWeapon(args[1].toUpperCase());

        if (weapon == null) {
            player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(
                    player, "weapon-command.invalid-weapon")));
            return;
        }

        weapon.savePDC(player);
        player.sendMessage(DungeonMessages.giveWeaponSuccess(weapon));
    }

    private void handleAbility(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(
                    player, "weapon-command.usage")));
            return;
        }

        String action = args[1].toLowerCase();
        String abilityName = args[2];

        WeaponAbility ability;
        try {
            ability = AbilityRegistry.getAbility(abilityName);
        } catch (IllegalArgumentException e) {
            Map<String, String> placeholders = Map.of("%ability%", abilityName);
            player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(
                    player, "weapon-command.invalid-ability", placeholders)));
            return;
        }

        ItemStack item = player.getInventory().getItemInMainHand();

        if (item.getType().isAir()) {
            player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(
                    player, "weapon-command.not-holding-weapon")));
            return;
        }

        Weapon weapon = WeaponManager.of(plugin).getWeapon(item);

        if (weapon == null) {
            player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(
                    player, "weapon-command.not-a-weapon")));
            return;
        }

        switch (action) {
            case "add" -> {
                weapon.getAvailableAbilities().getAbilities().forEach(a -> player.sendMessage("ability: " + a.getDisplayName()));

                if (weapon.unlockAbilities(player, ability)) {
                    Map<String, Object> placeholders = Map.of(
                            "%ability%", ability.getDisplayName(), "%weapon%", weapon.getDisplayName()
                    );

                    String formattedMessage = TranslatorAPI.of(prefix).getMessage(player, "weapon-command.ability-added");
                    player.sendMessage(DungeonMessages.abilitySuccess(prefix, player, formattedMessage, ability.getDisplayName(), weapon));
                } else {
                    player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(player, "weapon-command.ability-not-available")));
                }
            }
            case "remove" -> {
                if (weapon.removeAbility(player, ability)) {

                    String formattedMessage = TranslatorAPI.of(prefix).getMessage(player, "weapon-command.ability-removed");
                    player.sendMessage(DungeonMessages.abilitySuccess(prefix, player, formattedMessage, ability.getDisplayName(), weapon));
                } else {
                    player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(
                            player, "weapon-command.ability-not-present")));
                }
            }
            default -> player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix)
                    .getMessage(player, "weapon-command.usage")));
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) return List.of("give", "ability");

        if (args.length == 2) {
            return switch (args[0].toLowerCase()) {
                case "give" -> WeaponRegistry.getRegisteredTypes().stream().toList();
                case "ability" -> List.of("add", "remove");
                default -> List.of();
            };
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("ability")) {
            return AbilityRegistry.getAbilities().values().stream().map(WeaponAbility::getDisplayName).toList();
        }
        return List.of();
    }

}
