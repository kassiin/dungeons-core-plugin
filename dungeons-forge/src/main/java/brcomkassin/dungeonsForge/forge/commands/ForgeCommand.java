package brcomkassin.dungeonsForge.forge.commands;

import brcomkassin.commons.utils.FontConverter;
import brcomkassin.commons.utils.KItemBuilder;
import brcomkassin.dungeonsForge.forge.facade.ForgeFacade;
import brcomkassin.dungeonsForge.forge.recipe.ForgeRecipeConfiguration;
import brcomkassin.dungeonsForge.forge.utils.ForgeItemUtils;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ForgeCommand implements CommandExecutor, TabExecutor {

    private final ForgeFacade forgeFacade;

    public ForgeCommand(ForgeFacade forgeFacade) {
        this.forgeFacade = forgeFacade;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        if (!(commandSender instanceof Player player)) return true;

        switch (args[0]) {
            case "create" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUse: /forge create <name>");
                    return true;
                }
                forgeFacade.getForgeByName(args[1]).ifPresentOrElse(forge -> {
                    player.sendMessage("§cJá existe uma forja com esse nome!");
                }, () -> {
                    ItemStack itemBase = KItemBuilder.of(Material.STICK)
                            .setNameWithMCUtils("&6Gerador de Forja: " + args[1])
                            .setLoreWithMCUtils(List.of("§7Clique em um bloco para gerar uma forja"))
                            .build();

                    ItemStack forgeCreatorItem = ForgeItemUtils.setActivateForgeItem(itemBase, args[1]);
                    player.getInventory().addItem(forgeCreatorItem);
                });
            }
            case "reload" -> {
                if (!player.hasPermission("dforge.admin")) {
                    player.sendMessage("§cVocê não tem permissão para recarregar as receitas!");
                    return true;
                }

                forgeFacade.getForgeRecipeConfiguration().reload();
                player.sendMessage("§aReceitas da forja recarregadas com sucesso!");
            }
            case "configurator" -> {
                if (args.length < 1) {
                    player.sendMessage("§cUse: /forge configurator");
                    return true;
                }

                ItemStack itemBase = KItemBuilder.of(Material.TOTEM_OF_UNDYING)
                        .setNameWithMCUtils("§6Configurador de Forja")
                        .setLoreWithMCUtils(List.of("§7Clique em um bloco para criar ou remover pontos de uma forja"))
                        .build();

                ItemStack forgeConfiguratorItem = ForgeItemUtils.setAForgeConfiguratorItem(itemBase, "default");
                player.getInventory().addItem(forgeConfiguratorItem);
            }
        }

        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command
            command, @NotNull String s, @NotNull String @NotNull [] args) {
        if (args.length == 1) {
            return List.of("create", "configurator", "reload");
        }
        return List.of();
    }

}
