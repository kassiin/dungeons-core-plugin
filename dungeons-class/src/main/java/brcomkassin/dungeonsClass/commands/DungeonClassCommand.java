package brcomkassin.dungeonsClass.commands;

import brcomkassin.commons.utils.KGradient;
import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonsClass.DungeonsClassModule;
import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.data.model.MemberClass;
import brcomkassin.dungeonsClass.data.service.DungeonClassService;
import brcomkassin.dungeonsClass.internal.DungeonClassProvider;
import brcomkassin.dungeonstranslator.api.TranslatorAPI;
import brcomkassin.dungeonstranslator.lang.Lang;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class DungeonClassCommand implements CommandExecutor, TabExecutor {

    private final DungeonClassService classService;
    private final TranslatorAPI translator;
    private final Component prefix = KGradient.apply("[Classes]: ", KGradient.MultiColor.STELLAR, true);

    public DungeonClassCommand(DungeonClassProvider provider) {
        this.classService = provider.getDungeonClassService();
        this.translator = TranslatorAPI.of(DungeonsClassModule.getPrefix());
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender instanceof Player player) {
            handleMenuCommand(player);
            return true;
        }

        if (args.length == 0) return false;

        return switch (args[0].toLowerCase()) {
            case "pontos" -> handlePointsCommand(sender, args);
            case "entrar" -> handleJoinCommand(sender, args);
            case "sair" -> handleLeaveCommand(sender, args);
            default -> false;
        };
    }

    private void handleMenuCommand(Player player) {
        if (classService.playerContainsClass(player.getUniqueId())) {
            sendMessage(player, "already-have-class-menu");
            return;
        }
        Lang lang = TranslatorAPI.getLang(player);
        String menuToOpen = (lang == Lang.PT) ? "br/classes" : "en/classes";
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "dm open " + menuToOpen + " " + player.getName());
    }

    private boolean handlePointsCommand(CommandSender sender, String[] args) {
        if (args.length >= 4 && (args[1].equalsIgnoreCase("add") || args[1].equalsIgnoreCase("set"))) {
            return modifyPlayerPoints(sender, args);
        }
        return checkPlayerPoints(sender, args);
    }

    private boolean modifyPlayerPoints(CommandSender sender, String[] args) {
        int amount;
        try {
            amount = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            return false;
        }
        if (amount < 0) return false;

        return getTargetPlayer(sender, args[3]).map(target -> {
            Optional<MemberClass> optionalMemberClass = classService.getMemberClass(target.getUniqueId());
            if (optionalMemberClass.isEmpty()) {
                return false;
            }

            String action = args[1].toLowerCase();

            MemberClass memberClass = optionalMemberClass.get();

            if (action.equals("add")) {
                memberClass.addAttributePoints(amount);
            } else {
                memberClass.setAttributePoints(amount);
            }
            classService.save(memberClass);

            String notificationPath = action.equals("add") ? "points.notify-target-add" : "points.notify-target-set";
            sendMessage(target, notificationPath, Map.of("%points%", memberClass.getAttributePoints()));
            return true;
        }).orElse(false);
    }

    private boolean checkPlayerPoints(CommandSender sender, String[] args) {
        if (args.length < 2) return false;

        return getTargetPlayer(sender, args[1]).map(target ->
                classService.playerContainsClass(target.getUniqueId())
        ).orElse(false);
    }

    private boolean handleJoinCommand(CommandSender sender, String[] args) {
        if (args.length < 3) return false;

        String className = args[1];

        return getTargetPlayer(sender, args[2]).map(target -> {
            if (classService.playerContainsClass(target.getUniqueId()) || classService.getClass(className) == null) {
                return false;
            }

            classService.registerMemberInClass(new MemberClass(target.getUniqueId(), className));
            sendMessage(target, "join.notify-target", Map.of("%sender%", sender.getName(), "%class%", className));
            return true;
        }).orElse(false);
    }

    private boolean handleLeaveCommand(CommandSender sender, String[] args) {
        if (args.length < 2) return false;

        return getTargetPlayer(sender, args[1]).map(target -> {
            Optional<MemberClass> optionalMember = classService.getMemberClass(target.getUniqueId());
            if (optionalMember.isEmpty()) {
                return false;
            }

            classService.unregisterMemberInClass(optionalMember.get());
            sendMessage(target, "leave.notify-target", Map.of("%sender%", sender.getName()));
            return true;
        }).orElse(false);
    }

    private Optional<Player> getTargetPlayer(CommandSender sender, String playerName) {
        Player target = Bukkit.getPlayer(playerName);
        return Optional.ofNullable(target);
    }

    private void sendMessage(CommandSender sender, String path, Map<String, ?> placeholders) {
        if (!(sender instanceof Player player)) return;

        String translatedMessage = translator.getMessage(player, path, placeholders);
        Component messageComponent = LegacyComponentSerializer.legacyAmpersand().deserialize(translatedMessage);
        KMessage.Chat.send(player, prefix.append(messageComponent));
    }

    private void sendMessage(Player player, String path) {
        sendMessage(player, path, Collections.emptyMap());
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender player, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (player instanceof Player) {
            return Collections.emptyList();
        }

        String currentArg = args[args.length - 1].toLowerCase();
        List<String> suggestions = new ArrayList<>();

        switch (args.length) {
            case 1:
                suggestions.addAll(List.of("entrar", "sair", "pontos"));
                break;
            case 2:
                switch (args[0].toLowerCase()) {
                    case "entrar":
                        suggestions.addAll(classService.getAllClasses().stream()
                                .map(DungeonClass::getName)
                                .toList());
                        break;
                    case "sair":
                        Bukkit.getOnlinePlayers().forEach(p -> suggestions.add(p.getName()));
                        break;
                    case "pontos":
                        suggestions.add("<jogador>");
                        break;
                }
                break;
            case 3:
                if (args[0].equalsIgnoreCase("entrar")) {
                    Bukkit.getOnlinePlayers().forEach(p -> suggestions.add(p.getName()));
                } else if (args[0].equalsIgnoreCase("pontos")) {
                    suggestions.addAll(List.of("add", "set"));
                }
                break;
            case 4:
                if (args[0].equalsIgnoreCase("pontos")) {
                    suggestions.add("<quantia>");
                }
                break;
            case 5:
                if (args[0].equalsIgnoreCase("pontos")) {
                    Bukkit.getOnlinePlayers().forEach(p -> suggestions.add(p.getName()));
                }
                break;
        }

        return suggestions.stream()
                .filter(s -> s.toLowerCase().startsWith(currentArg))
                .sorted()
                .collect(Collectors.toList());
    }
}