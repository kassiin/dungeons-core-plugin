package brcomkassin.dungeonsAttributes.commands;

import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonsAttributes.AttributeType;
import brcomkassin.dungeonsAttributes.DungeonsAttributesModule;
import brcomkassin.dungeonsAttributes.api.AttributeAPI;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.*;

public class AttributeCommand implements TabExecutor {

    private final AttributeAPI attributeAPI;
    private final TranslatorPrefix prefix = DungeonsAttributesModule.getPrefix();

    public AttributeCommand(AttributeAPI attributeAPI) {
        this.attributeAPI = attributeAPI;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player executor)) {
            sender.sendMessage("O comando deve ser executado por um jogador.");
            return true;
        }

        if (!executor.isOp()) return true;

        if (args.length < 2) {
            sendMessage(executor, "attribute-usage", null);
            return true;
        }

        String action = args[0].toLowerCase();
        AttributeType type = AttributeType.fromString(args[1]);

        if (type == null) {
            sendMessage(executor, "attribute-invalid", null);
            return true;
        }

        Player target = executor;

        boolean isBase = action.equals("base");
        boolean hasTarget = (!isBase && args.length >= 4) || (isBase && args.length >= 3);

        if (hasTarget) {
            String targetName = isBase ? args[2] : args[3];
            Player found = executor.getServer().getPlayerExact(targetName);

            if (found == null) {
                sendMessage(executor, "attribute-target-not-found", Map.of("%target%", targetName));
                return true;
            }

            if (!executor.hasPermission("dungeons.attribute.others")) {
                sendMessage(executor, "attribute-no-permission-others", null);
                return true;
            }

            target = found;
        }

        try {
            String actionKey = getActionKey(action);
            switch (action) {
                case "add" -> {
                    if (args.length < 3) {
                        sendMessage(executor, "attribute-missing-value", Map.of("%action%", TranslatorAPI.of(prefix).getMessage(executor, actionKey)));
                        return true;
                    }
                    double value = parseDoubleOrFail(args[2], executor);
                    if (Double.isNaN(value)) return true;

                    attributeAPI.add(target, type, value);
                    target.setHealth(value);
                    sendMessage(executor, "attribute-add-success", Map.of(
                            "%value%", format(value),
                            "%attribute%", type.name().toLowerCase(),
                            "%target%", target.getName()
                    ));
                }

                case "set" -> {
                    if (args.length < 3) {
                        sendMessage(executor, "attribute-missing-value", Map.of("%action%", TranslatorAPI.of(prefix).getMessage(executor, actionKey)));
                        return true;
                    }
                    double value = parseDoubleOrFail(args[2], executor);
                    if (Double.isNaN(value)) return true;

                    attributeAPI.set(target, type, value);
                    target.setHealth(value);
                    sendMessage(executor, "attribute-set-success", Map.of(
                            "%value%", format(value),
                            "%attribute%", type.name().toLowerCase(),
                            "%target%", target.getName()
                    ));
                }

                case "base" -> {
                    attributeAPI.reset(target, type);
                    sendMessage(executor, "attribute-reset-success", Map.of(
                            "%attribute%", type.name().toLowerCase(),
                            "%target%", target.getName()
                    ));
                }

                default -> sendMessage(executor, "attribute-invalid-action", null);
            }
        } catch (Exception e) {
            sendMessage(executor, "attribute-error-generic", null);
            e.printStackTrace();
        }

        return true;
    }

    private void sendMessage(Player player, String key, Map<String, String> placeholders) {
        String msg = TranslatorAPI.of(prefix).getMessage(player, key);
        if (placeholders != null) {
            for (var entry : placeholders.entrySet()) {
                msg = msg.replace(entry.getKey(), entry.getValue());
            }
        }
        KMessage.Chat.send(player, msg);
    }

    private double parseDoubleOrFail(String input, Player executor) {
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            sendMessage(executor, "attribute-invalid-value", Map.of("%value%", input));
            return Double.NaN;
        }
    }

    private String format(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private String getActionKey(String action) {
        return switch (action) {
            case "add" -> "attribute-action-add";
            case "set" -> "attribute-action-set";
            case "base" -> "attribute-action-base";
            default -> "attribute-invalid-action";
        };
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("add", "set", "base").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }

        if (args.length == 2) {
            return Arrays.stream(AttributeType.values())
                    .map(type -> type.name().toLowerCase())
                    .filter(s -> s.startsWith(args[1].toLowerCase()))
                    .toList();
        }

        if (args.length == 4 || (args.length == 3 && args[0].equalsIgnoreCase("base"))) {
            return sender.getServer().getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
                    .toList();
        }

        return Collections.emptyList();
    }
}
