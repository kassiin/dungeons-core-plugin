package brcomkassin.dungeonsCrates.crate.command;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KMessage;
import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.cache.CrateRegistry;
import brcomkassin.dungeonsCrates.crate.service.CrateService;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CrateCommand implements TabExecutor {

    private final CrateService service;
    private final GenericRegistry<String, Crate> registry;
    private final TranslatorAPI translator = DungeonsCratesModule.getTranslator();

    public CrateCommand(CrateService service,
                        GenericRegistry<String, Crate> registry) {
        this.service = service;
        this.registry = registry;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                KMessage.Chat.send(player, translator.getMessage(player, "crate-command.usage"));
            } else {
                sender.sendMessage("Uso: /crate <list|open|give|reload>");
            }
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "list" -> {
                if (sender instanceof Player player) {
                    KMessage.Chat.send(player, translator.getMessage(player, "crate-command.list-header"));
                    for (Crate crate : registry.getAllValues()) {
                        KMessage.Chat.send(player,translator.getMessage(player, "crate-command.list-entry", Map.of(
                                "{crate_id}", crate.getId(),
                                "{crate_name}", crate.getName()
                        )));
                    }
                }
            }
            case "give" -> {
                if (args.length < 3) {
                    if (sender instanceof Player player) {
                        KMessage.Chat.send(player,translator.getMessage(player, "crate-command.give-usage"));
                    }
                    return true;
                }

                Player target = Bukkit.getPlayerExact(args[1]);
                String crateId = args[2];
                if (target == null) {
                    if (sender instanceof Player player) {
                        KMessage.Chat.send(player,translator.getMessage(player, "crate-command.player-not-found"));
                    }
                    return true;
                }

                Optional<Crate> crateOpt = service.giveCrateToPlayer(target, crateId);

                crateOpt.ifPresentOrElse(
                        crate -> {
                            if (sender instanceof Player player) {
                                KMessage.Chat.send(player,translator.getMessage(player,
                                        "crate-command.crate-given-sender", Map.of(
                                                "{crate_name}", crate.getName(),
                                                "{player}", target.getName()
                                        )));
                            }
                            KMessage.Chat.send(target, translator.getMessage(target,
                                    "crate-command.crate-given-target", Map.of(
                                            "{crate_name}", crate.getName()
                                    )));
                        },
                        () -> {
                            if (sender instanceof Player player) {
                                KMessage.Chat.send(player,translator.getMessage(player, "crate-command.crate-not-found", Map.of(
                                        "{crate_id}", crateId
                                )));
                            }
                        }
                );
            }
            case "reload" -> {
                service.reload();
                if (sender instanceof Player player) {
                    KMessage.Chat.send(player,translator.getMessage(player, "crate-command.reload"));
                }
                KColoredLogger.info("Crates reloaded");
            }
            default -> {
                if (sender instanceof Player player) {
                    KMessage.Chat.send(player,translator.getMessage(player, "crate-command.unknown-subcommand"));
                }
            }
        }
        return true;
    }


    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("list");
            completions.add("give");
            completions.add("reload");
            completions.add("killall");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            completions.addAll(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            completions.addAll(registry.getAllKeys());
        }
        return completions;
    }
}