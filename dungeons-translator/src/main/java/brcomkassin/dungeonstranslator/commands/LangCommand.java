package brcomkassin.dungeonstranslator.commands;

import brcomkassin.dungeonstranslator.api.TranslatorAPI;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class LangCommand implements CommandExecutor {

    private final JavaPlugin plugin;
    public LangCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if (!sender.hasPermission("dungeonstranslator.reload")) {
            sender.sendMessage(ChatColor.RED + "Você não tem permissão para executar este comando.");
            return true;
        }
        try {
            TranslatorAPI.reloadAll(plugin);
            sender.sendMessage(ChatColor.GREEN + "Todos os ficheiros de tradução foram recarregados com sucesso!");
        } catch (Exception e) {
            sender.sendMessage(ChatColor.RED + "Ocorreu um erro ao recarregar as traduções. Verifique a consola.");
            e.printStackTrace();
        }
        return true;
    }
}
