package brcomkassin.dungeonsDungeon.dungeon.command;

import brcomkassin.dungeonsDungeon.dungeon.Dungeon;
import brcomkassin.dungeonsDungeon.dungeon.DungeonContext;
import brcomkassin.dungeonsDungeon.dungeon.service.DungeonService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DungeonCommand implements CommandExecutor, TabExecutor {

    private final DungeonService dungeonService;

    public DungeonCommand(DungeonService dungeonService) {
        this.dungeonService = dungeonService;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (args.length < 1) {
            player.sendMessage("Usage: /dungeon <name>");
            return true;
        }
        String arg = args[0];

        if (arg.equalsIgnoreCase("reload")) {

            return true;
        }


        Optional<Dungeon> dungeonOptional = dungeonService.findDungeon(arg);

        if (dungeonOptional.isPresent()) {
            Dungeon dungeon = dungeonOptional.get();
            dungeonService.preparingDungeon(player, dungeon);
            player.sendMessage("You have joined the dungeon");
            return true;
        }
        player.sendMessage("Dungeon not found");
        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return new ArrayList<>(dungeonService.getAllDungeons().stream().map(Dungeon::getName)
                    .filter(name -> name.startsWith(args[0]))
                    .toList());
        }
        return List.of();
    }

}
