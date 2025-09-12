package brcomkassin.dungeonsEventListening.region.command;

import brcomkassin.dungeonsEventListening.region.PlayerRegionSelection;
import brcomkassin.dungeonsEventListening.region.Region;
import brcomkassin.dungeonsEventListening.region.manager.RegionManager;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class RegionCommand implements CommandExecutor, TabExecutor {
    private final RegionManager regionManager;
    private final PlayerRegionSelection selectionManager;

    public RegionCommand(RegionManager regionManager, PlayerRegionSelection selectionManager) {
        this.regionManager = regionManager;
        this.selectionManager = selectionManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cApenas jogadores podem usar este comando.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("§cUso correto: /d-regions <pos1|pos2|save|delete|list> [args]");
            return true;
        }

        String subCommand = args[0].toLowerCase();
        Location location = player.getLocation().getBlock().getLocation();
        String regionId;

        switch (subCommand) {
            case "pos1":
                selectionManager.setPos1(player.getUniqueId(), location);
                player.sendMessage("§aPosição 1 definida em: " + location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ());
                break;
            case "pos2":
                selectionManager.setPos2(player.getUniqueId(), location);
                player.sendMessage("§aPosição 2 definida em: " + location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ());
                break;
            case "save":
                if (args.length < 2) {
                    player.sendMessage("§cUso correto: /d-regions save <nome>");
                    return true;
                }
                regionId = args[1];

                if (regionManager.getRegion(regionId).isPresent()) {
                    player.sendMessage("§cJá existe uma região com este nome.");
                    return true;
                }

                if (!selectionManager.hasSelection(player.getUniqueId())) {
                    player.sendMessage("§cVocê precisa selecionar a Pos1 e a Pos2 primeiro.");
                    return true;
                }

                Location pos1 = selectionManager.getPos1(player.getUniqueId());
                Location pos2 = selectionManager.getPos2(player.getUniqueId());

                Region newRegion = new Region(regionId, pos1, pos2);

                regionManager.addRegion(newRegion);
                selectionManager.clearSelection(player.getUniqueId());
                player.sendMessage("§aRegião '" + regionId + "' criada e salva com sucesso!");
                break;
            case "remove":
                if (args.length < 2) {
                    player.sendMessage("§cUso correto: /d-regions remove <nome>");
                    return true;
                }
                regionId = args[1];

                if (regionManager.getRegion(regionId).isEmpty()) {
                    player.sendMessage("§cNão existe uma região com este nome.");
                    return true;
                }
                regionManager.removeRegion(regionId);
                player.sendMessage("§aRegião '" + regionId + "' removida com sucesso!");
                break;
            default:
                player.sendMessage("§cSub-comando inválido. Use /d-regions <pos1|pos2|save>.");
                return true;
        }

        return true;
    }

    @Override
    public @NotNull List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            completions.add("pos1");
            completions.add("pos2");
            completions.add("save");
            completions.add("remove");
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("remove")) {
                regionManager.getAllRegions().forEach(region -> completions.add(region.getId()));
            }
        }
        return completions;
    }
}
