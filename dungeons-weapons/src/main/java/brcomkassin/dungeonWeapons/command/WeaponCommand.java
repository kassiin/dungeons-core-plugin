package brcomkassin.dungeonWeapons.command;

import brcomkassin.commons.utils.KGradient;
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
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import com.mojang.authlib.GameProfile;
import kr.toxicity.model.api.BetterModel;
import kr.toxicity.model.api.animation.AnimationIterator;
import kr.toxicity.model.api.animation.AnimationModifier;
import kr.toxicity.model.api.tracker.EntityHideOption;
import kr.toxicity.model.api.tracker.EntityTracker;
import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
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
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

@AllArgsConstructor
public class WeaponCommand implements CommandExecutor, TabExecutor {

    private final Component prefixComponent = KGradient.apply(
            "[" + DungeonWeaponsModule.getPrefix().getPrefix() + "]: ",
            KGradient.Pinks.AETHER.end(),
            KGradient.Pinks.AETHER.start(), true);

    private final TranslatorPrefix prefix = DungeonWeaponsModule.getPrefix();

    private JavaPlugin plugin;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando apenas pode ser usado por jogadores.");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix)
                    .getMessage(player, "weapon-command.usage")));
            player.sendMessage("a");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give" -> handleGive(player, args);
            case "ability" -> handleAbility(player, args);
            case "update" -> handleUpdate(player, args);
            case "reload" -> reload(player);
            case "test" -> {
                EntityTracker tracker = BetterModel.limb("steve")
                        .map(r -> r.getOrCreate(player, new GameProfile(player.getUniqueId(), player.getName()), false))
                        .get();

                tracker.hideOption(new EntityHideOption(
                        false,
                        tracker.hideOption().fire(),
                        tracker.hideOption().visibility(),
                        tracker.hideOption().glowing()
                ));

                AnimationModifier modifier = AnimationModifier.builder()
                        .type(AnimationIterator.Type.PLAY_ONCE)
                        .build();

                if (tracker == null) return true;
                tracker.animate("roll", modifier);
            }
            case "spawn" -> {
                for (double a = 0; a < 360; a += 20) {
                    double radians = Math.toRadians(a);
                    double x = Math.cos(radians) * 3;
                    double z = Math.sin(radians) * 3;
                    player.getWorld().spawnEntity(player.getLocation().clone().add(x, 0.5, z), EntityType.IRON_GOLEM);
                }
            }
            default -> {
                player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(
                        player, "weapon-command.usage")));
            }
        }
        return true;
    }

    private void reload(CommandSender sender) {
        if (sender instanceof Player player) {

            Component finalMessage = prefixComponent.append(KGradient.apply("Armas recarregadas com sucesso!",
                    KGradient.BluesAndCyans.CRYSTAL.start(), KGradient.BluesAndCyans.CRYSTAL.end(), false));

            player.sendMessage(finalMessage);
            DungeonWeaponsModule.getWeaponLoader().loadWeapons();
            return;
        }
        plugin.getLogger().info("Armas recarregadas com sucesso!");
        DungeonWeaponsModule.getWeaponLoader().loadWeapons();
    }

    private void handleUpdate(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage("Uso: /weapon update <damage|level|rarity> <get|set> [valor]");
            return;
        }

        Weapon weapon = WeaponManager.of(plugin).getWeapon(player.getInventory().getItemInMainHand());
        if (weapon == null) {
            player.sendMessage("Você precisa estar segurando uma arma válida.");
            return;
        }

        String field = args[1].toLowerCase();
        String action = args[2].toLowerCase();

        try {
            switch (field) {
                case "damage" -> {
                    if ("get".equals(action)) {
                        player.sendMessage("§e[Dano] §7Atual sem multiplicador: §a" + weapon.getDamage());
                        player.sendMessage("§e[Dano] §7Atual com multiplicador: §a" + weapon.getDamageWithMultiplier());
                    } else if ("set".equals(action)) {
                        if (args.length < 4) {
                            player.sendMessage("§cUso correto: /weapon update damage set <valor>");
                            return;
                        }
                        double oldDamage = weapon.getDamage();
                        double damage = Double.parseDouble(args[3]);

                        weapon.updateStats(player, damage, weapon.getLevel(), weapon.getRarity());

                        player.sendMessage("§a[Dano] §7Alterado de §c" + oldDamage + " §7para §a" + damage + " §7(sem multiplicador).");
                        player.sendMessage("§a[Dano] §7Com multiplicador: §a" + weapon.getDamageWithMultiplier());
                    } else {
                        player.sendMessage("§cAção inválida! Use §eget §cou §eset§c.");
                    }
                }
                case "level" -> {
                    if ("get".equals(action)) {
                        player.sendMessage("§e[Nível] §7Atual: §a" + weapon.getLevel());
                        player.sendMessage("§e[Dano] §7Sem multiplicador: §a" + weapon.getDamage());
                        player.sendMessage("§e[Dano] §7Com multiplicador: §a" + weapon.getDamageWithMultiplier());
                    } else if ("set".equals(action)) {
                        if (args.length < 4) {
                            player.sendMessage("§cUso correto: /weapon update level set <valor>");
                            return;
                        }
                        int oldLevel = weapon.getLevel();
                        double oldDamage = weapon.getDamage();
                        double oldDamageMult = weapon.getDamageWithMultiplier();

                        int level = Integer.parseInt(args[3]);
                        weapon.updateStats(player, weapon.getBaseDamage(), level, weapon.getRarity());

                        double newDamage = weapon.getDamage();
                        double newDamageMult = weapon.getDamageWithMultiplier();

                        player.sendMessage("§a[Nível] §7Alterado de §c" + oldLevel + " §7para §a" + level);
                        player.sendMessage("§e[Dano] §7Sem multiplicador: §c" + oldDamage + " §7→ §a" + newDamage);
                        player.sendMessage("§e[Dano] §7Com multiplicador: §c" + oldDamageMult + " §7→ §a" + newDamageMult);
                    } else {
                        player.sendMessage("§cAção inválida! Use §eget §cou §eset§c.");
                    }
                }
                case "rarity" -> {
                    if ("get".equals(action)) {
                        player.sendMessage("§e[Raridade] §7Atual: §b" + weapon.getRarity().name());
                        player.sendMessage("§e[Raridade] §7Multiplicador: §a" + weapon.getRarity().getMultiplier());
                    } else if ("set".equals(action)) {
                        if (args.length < 4) {
                            player.sendMessage("§cUso correto: /weapon update rarity set <valor>");
                            return;
                        }
                        WeaponRarity oldRarity = weapon.getRarity();
                        WeaponRarity rarity = WeaponRarity.valueOf(args[3].toUpperCase());

                        weapon.updateStats(player, weapon.getDamage(), weapon.getLevel(), rarity);

                        player.sendMessage("§a[Raridade] §7Alterada de §c" + oldRarity.name() + " §7para §b" + rarity.name());
                        player.sendMessage("§e[Raridade] §7Multiplicador atual: §a" + rarity.getMultiplier());
                        player.sendMessage("§e[Dano] §7Sem multiplicador: §a" + weapon.getDamage());
                        player.sendMessage("§e[Dano] §7Com multiplicador: §a" + weapon.getDamageWithMultiplier());
                    } else {
                        player.sendMessage("§cAção inválida! Use §eget §cou §eset§c.");
                    }
                }
                default -> player.sendMessage("§cCampo inválido! Use §edamage§c, §elevel§c ou §erarity§c.");
            }
        } catch (Exception e) {
            player.sendMessage("§cValor inválido para §e" + field + "§c: " + e.getMessage());
        }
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

        weapon.savePDC(player, false);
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

        Optional<WeaponAbility> abilityOptional = AbilityRegistry.getAbility(abilityName);

        if (abilityOptional.isEmpty()) {
            player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix).getMessage(
                    player, "weapon-command.invalid-ability", Map.of("%ability%", abilityName))));
            return;
        }

        WeaponAbility ability = abilityOptional.get();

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
                Set<WeaponAbility> abilities = weapon.getAvailableAbilities().getAbilities();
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
            case "register" -> {
                String message = TranslatorAPI.of(prefix).getMessage(player, "ability-registered",
                        Map.of("%ability%", ability.getDisplayName()));
                weapon.registerAbility(player, ability);
                KMessage.Chat.send(player, message);
            }
            default -> player.sendMessage(DungeonMessages.error(TranslatorAPI.of(prefix)
                    .getMessage(player, "weapon-command.usage")));
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return filter(List.of("give", "ability", "update", "reload"), args[0]);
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
                                    .toList(), args[2]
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
