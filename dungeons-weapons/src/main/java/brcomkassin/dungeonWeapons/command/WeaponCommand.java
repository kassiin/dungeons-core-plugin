package brcomkassin.dungeonWeapons.command;

import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonWeapons.DungeonMessages;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.registry.AbilityRegistry;
import brcomkassin.dungeonWeapons.registry.WeaponRegistry;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponRarity;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import brcomkassin.dungeonstranslator.lang.Lang;
import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

@AllArgsConstructor
public class WeaponCommand implements CommandExecutor, TabExecutor {

    private final TranslatorAPI translator = DungeonWeaponsModule.getTranslator();
    private final JavaPlugin plugin;

    private Component translateAndDeserialize(String message) {
        String legacyTranslated = ChatColor.translateAlternateColorCodes('&', message);
        return MiniMessage.miniMessage().deserialize(legacyTranslated);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            String msg = translator.getMessage(Lang.PT, "weapon-command.only-players");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', msg));
            return true;
        }

        if (args.length < 1) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.usage"))
            );
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give" -> handleGive(player, args);
            case "ability" -> handleAbility(player, args);
            case "update" -> handleUpdate(player, args);
            case "reload" -> reload(player);
            default -> KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.usage"))
            );
        }
        return true;
    }

    private void reload(CommandSender sender) {
        DungeonWeaponsModule.getWeaponLoader().loadWeapons();
        String translatedMsg = translator.getMessage(Lang.PT, "weapon-command.reload-success");

        if (sender instanceof Player player) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.reload-success"))
            );
        } else {
            plugin.getLogger().info(ChatColor.translateAlternateColorCodes('&', translatedMsg));
        }
    }

    private void handleUpdate(Player player, String[] args) {
        if (args.length < 3) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.update.usage")));
            return;
        }

        Weapon weapon = WeaponManager.of(plugin).getWeapon(player.getInventory().getItemInMainHand());
        if (weapon == null) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.not-a-weapon"))
            );
            return;
        }

        String field = args[1].toLowerCase();
        String action = args[2].toLowerCase();

        try {
            switch (field) {
                case "damage" -> handleUpdateDamage(player, weapon, action, args);
                case "level" -> handleUpdateLevel(player, weapon, action, args);
                case "rarity" -> handleUpdateRarity(player, weapon, action, args);
                default -> KMessage.Chat.send(player, translateAndDeserialize(
                        translator.getMessage(player, "weapon-command.update.invalid-field"))
                );
            }
        } catch (Exception e) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.update.invalid-value", Map.of(
                            "{field}", field,
                            "{error}", e.getMessage()
                    ))
            ));
        }
    }

    private void handleUpdateDamage(Player player, Weapon weapon, String action, String[] args) {
        if ("get".equals(action)) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.update.damage.get.current", Map.of(
                            "{damage_no_multiplier}", weapon.getDamage(),
                            "{damage_with_multiplier}", weapon.getDamageWithMultiplier()
                    ))
            ));
            return;
        }
        if ("set".equals(action)) {
            if (args.length < 4) {
                KMessage.Chat.send(player, translateAndDeserialize(
                        translator.getMessage(player, "weapon-command.update.damage.set.usage"))
                );
                return;
            }
            double oldDamage = weapon.getDamage();
            double damage = Double.parseDouble(args[3]);
            weapon.updateStats(player, damage, weapon.getLevel(), weapon.getRarity());

            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.update.damage.set.success", Map.of(
                            "{old_damage}", oldDamage,
                            "{new_damage}", damage,
                            "{damage_with_multiplier}", weapon.getDamageWithMultiplier()
                    ))
            ));
            return;
        }
        KMessage.Chat.send(player, translateAndDeserialize(
                translator.getMessage(player, "weapon-command.update.invalid-action"))
        );
    }

    private void handleUpdateLevel(Player player, Weapon weapon, String action, String[] args) {
        if ("get".equals(action)) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.update.level.get.current", Map.of(
                            "{level}", weapon.getLevel(),
                            "{damage_no_multiplier}", weapon.getDamage(),
                            "{damage_with_multiplier}", weapon.getDamageWithMultiplier()
                    ))
            ));
            return;
        }
        if ("set".equals(action)) {
            if (args.length < 4) {
                KMessage.Chat.send(player, translateAndDeserialize(
                        translator.getMessage(player, "weapon-command.update.level.set.usage"))
                );
                return;
            }
            int oldLevel = weapon.getLevel();
            double oldDamage = weapon.getDamage();
            double oldDamageMult = weapon.getDamageWithMultiplier();
            int level = Integer.parseInt(args[3]);
            weapon.updateStats(player, weapon.getBaseDamage(), level, weapon.getRarity());

            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.update.level.set.success", Map.of(
                            "{old_level}", oldLevel,
                            "{new_level}", level,
                            "{old_damage_no_multiplier}", oldDamage,
                            "{new_damage_no_multiplier}", weapon.getDamage(),
                            "{old_damage_with_multiplier}", oldDamageMult,
                            "{new_damage_with_multiplier}", weapon.getDamageWithMultiplier()
                    ))
            ));
            return;
        }
        KMessage.Chat.send(player, translateAndDeserialize(
                translator.getMessage(player, "weapon-command.update.invalid-action"))
        );
    }

    private void handleUpdateRarity(Player player, Weapon weapon, String action, String[] args) {
        if ("get".equals(action)) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.update.rarity.get.current", Map.of(
                            "{rarity}", weapon.getRarity().name(),
                            "{multiplier}", weapon.getRarity().getMultiplier()
                    ))
            ));
            return;
        }
        if ("set".equals(action)) {
            if (args.length < 4) {
                KMessage.Chat.send(player, translateAndDeserialize(
                        translator.getMessage(player, "weapon-command.update.rarity.set.usage"))
                );
                return;
            }
            WeaponRarity oldRarity = weapon.getRarity();
            WeaponRarity rarity = WeaponRarity.valueOf(args[3].toUpperCase());
            weapon.updateStats(player, weapon.getDamage(), weapon.getLevel(), rarity);
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.update.rarity.set.success", Map.of(
                            "{old_rarity}", oldRarity.name(),
                            "{new_rarity}", rarity.name(),
                            "{multiplier}", rarity.getMultiplier(),
                            "{damage_with_multiplier}", weapon.getDamageWithMultiplier()
                    ))
            ));
            return;
        }
        KMessage.Chat.send(player, translateAndDeserialize(
                translator.getMessage(player, "weapon-command.update.invalid-action"))
        );
    }

    private void handleGive(Player player, String[] args) {
        if (args.length < 2) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.usage"))
            );
            return;
        }

        Weapon weapon = WeaponManager.of(plugin).getWeapon(args[1].toUpperCase());
        if (weapon == null) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.invalid-weapon"))
            );
            return;
        }

        weapon.savePDC(player, false);

        String translatedStart = translator.getMessage(player, "weapon-command.give-success-start");
        String translatedEnd = translator.getMessage(player, "weapon-command.give-success-end");

        Component translateAndDeserializeS = translateAndDeserialize(translatedStart);
        Component translateAndDeserializeE = translateAndDeserialize(translatedEnd);

        Component finalMessage = translateAndDeserializeS
                .append(weapon.getDisplayName())
                .append(translateAndDeserializeE);

        KMessage.Chat.send(player, DungeonMessages.success(finalMessage));
    }

    private void handleAbility(Player player, String[] args) {
        if (args.length < 3) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.usage"))
            );
            return;
        }
        String action = args[1].toLowerCase();
        String abilityName = args[2];
        Optional<WeaponAbility> abilityOptional = AbilityRegistry.getAbility(abilityName);
        if (abilityOptional.isEmpty()) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.invalid-ability", Map.of("{ability}", abilityName))
            ));
            return;
        }
        WeaponAbility ability = abilityOptional.get();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir()) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.not-holding-weapon"))
            );
            return;
        }
        Weapon weapon = WeaponManager.of(plugin).getWeapon(item);
        if (weapon == null) {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.not-a-weapon"))
            );
            return;
        }
        switch (action) {
            case "add" -> handleAddAbility(player, weapon, ability);
            case "remove" -> handleRemoveAbility(player, weapon, ability);
            case "register" -> handleRegisterAbility(player, weapon, ability);
            default -> KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.usage"))
            );
        }
    }

    private void handleAddAbility(Player player, Weapon weapon, WeaponAbility ability) {
        if (weapon.unlockAbilities(player, ability)) {
            String translatedMsg = translator.getMessage(player, "weapon-command.ability-added", Map.of(
                    "{ability}", ability.getDisplayName(),
                    "{weapon}", weapon.getDisplayName()
            ));
            Component finalMessage = translateAndDeserialize(translatedMsg);
            KMessage.Chat.send(player, DungeonMessages.success(finalMessage));
        } else {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.ability-not-available"))
            );
        }
    }

    private void handleRemoveAbility(Player player, Weapon weapon, WeaponAbility ability) {
        if (weapon.removeAbility(player, ability)) {
            String translatedMsg = translator.getMessage(player, "weapon-command.ability-removed", Map.of(
                    "{ability}", ability.getDisplayName(),
                    "{weapon}", weapon.getDisplayName()
            ));
            Component finalMessage = translateAndDeserialize(translatedMsg);
            KMessage.Chat.send(player, DungeonMessages.success(finalMessage));
        } else {
            KMessage.Chat.send(player, translateAndDeserialize(
                    translator.getMessage(player, "weapon-command.ability-not-present"))
            );
        }
    }

    private void handleRegisterAbility(Player player, Weapon weapon, WeaponAbility ability) {
        String message = translator.getMessage(player, "ability-registered", Map.of("{ability}", ability.getDisplayName()));

        Component finalMessage = translateAndDeserialize(message);
        weapon.registerAbility(player, ability);
        KMessage.Chat.send(player, DungeonMessages.success(finalMessage));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return filter(List.of("give", "ability", "update", "reload", "spawn"), args[0]);
        }
        if (args.length == 2) {
            return switch (args[0].toLowerCase()) {
                case "give" -> filter(WeaponRegistry.getRegisteredTypes().stream().toList(), args[1]);
                case "ability" -> filter(List.of("add", "remove", "register"), args[1]);
                case "update" -> filter(List.of("damage", "level", "rarity"), args[1]);
                default -> List.of();
            };
        }
        if (args.length == 3) {
            if (args[0].equalsIgnoreCase("ability")) {
                String subArg = args[1].toLowerCase();
                if (subArg.equals("register")) {
                    return filter(
                            AbilityRegistry.getAbilities().values().stream()
                                    .map(WeaponAbility::getDisplayName)
                                    .toList(),
                            args[2]
                    );
                }
                if (!(sender instanceof Player player)) return List.of();
                Weapon weapon = WeaponManager.of(plugin).getWeapon(player.getInventory().getItemInMainHand());
                if (weapon == null) return List.of();
                List<String> abilities = weapon.getAvailableAbilities().getAbilities().stream()
                        .map(WeaponAbility::getDisplayName)
                        .toList();
                return filter(abilities, args[2]);
            }
            if (args[0].equalsIgnoreCase("update")) {
                String field = args[1].toLowerCase();
                if ("rarity".equals(field)) {
                    return filter(
                            Stream.of(WeaponRarity.values())
                                    .map(Enum::name)
                                    .toList(),
                            args[2]
                    );
                } else if ("damage".equals(field) || "level".equals(field)) {
                    return filter(List.of("get", "set"), args[2]);
                }
            }
        }
        if (args.length == 4) {
            if (args[0].equalsIgnoreCase("update")) {
                String field = args[1].toLowerCase();
                String action = args[2].toLowerCase();
                if ("set".equals(action)) {
                    if ("rarity".equals(field)) {
                        return filter(
                                Stream.of(WeaponRarity.values())
                                        .map(Enum::name)
                                        .toList(),
                                args[3]
                        );
                    }
                }
            }
        }
        return List.of();
    }

    private List<String> filter(List<String> options, String input) {
        return options.stream()
                .filter(s -> s.toLowerCase().startsWith(input.toLowerCase()))
                .sorted()
                .toList();
    }
}