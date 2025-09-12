package brcomkassin.dungeonsCrates.crate.command;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KMessage;
import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsCrates.crate.Crate;
import brcomkassin.dungeonsCrates.crate.cache.CrateRegistry;
import brcomkassin.dungeonsCrates.crate.service.CrateService;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CrateCommand implements TabExecutor {

    private final CrateService service;
    private final GenericRegistry<String, Crate> registry;

    public CrateCommand(CrateService service,
                        GenericRegistry<String, Crate> registry) {
        this.service = service;
        this.registry = registry;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§eUso: /crate <list|open|give|reload>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "list" -> {
                sender.sendMessage("§aCrates disponíveis:");
                for (Crate crate : registry.getAllValues()) {
                    sender.sendMessage(" §7- §f" + crate.getId() + " §8(" + crate.getName() + ")");
                }
            }
            case "killall" -> {
                if (sender instanceof Player player) {
                    player.getWorld().getEntities().stream()
                            .filter(entity -> !(entity instanceof Player) || !entity.isPersistent())
                            .forEach(Entity::remove);
                }
            }
            case "give" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cUso: /crate give <jogador> <crateId>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                String crateId = args[2];
                if (target == null) {
                    sender.sendMessage("§cJogador não encontrado.");
                    return true;
                }

                Optional<Crate> crateOpt = service.giveCrateToPlayer(target, crateId);

                crateOpt.ifPresentOrElse(
                        crate -> {
                            sender.sendMessage("§aVocê deu a crate §e" + crate.getName() + " §apara §e" + target.getName());
                            KMessage.Chat.send(target, "&aVocê recebeu uma crate: &e" + crate.getName());
                        },
                        () -> sender.sendMessage("§cCrate não encontrada: " + crateId)
                );
            }

            case "reload" -> {
                service.reload();
                sender.sendMessage("§aCrates reloaded");
                KColoredLogger.info("Crates reloaded");
            }
            default -> sender.sendMessage("§cSubcomando desconhecido. Use: list, killall, give, reload");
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