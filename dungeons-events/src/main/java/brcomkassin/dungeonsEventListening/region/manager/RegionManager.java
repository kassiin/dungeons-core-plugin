package brcomkassin.dungeonsEventListening.region.manager;

import brcomkassin.dungeonsEventListening.region.CachePlayersInRegion;
import brcomkassin.dungeonsEventListening.region.Region;
import brcomkassin.dungeonsEventListening.region.RegionConfiguration;
import brcomkassin.dungeonsEventListening.region.events.RegionEnterEvent;
import brcomkassin.dungeonsEventListening.region.events.RegionLeaveEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public final class RegionManager {

    private static RegionManager instance;
    private final JavaPlugin plugin;
    private final RegionConfiguration regionConfiguration;

    private RegionManager(JavaPlugin plugin) {
        this.regionConfiguration = new RegionConfiguration(plugin);
        this.plugin = plugin;
    }

    public static RegionManager getInstance(JavaPlugin plugin) {
        if (instance == null) {
            instance = new RegionManager(plugin);
        }
        return instance;
    }

    public void addRegion(Region region) {
        regionConfiguration.getRegions().put(region.getId().toLowerCase(), region);
        regionConfiguration.saveRegions();
    }

    public void removeRegion(String id) {
        regionConfiguration.getRegions().remove(id.toLowerCase());
        regionConfiguration.saveRegions();
    }

    public Optional<Region> getRegionAt(Location location) {
        for (Region region : regionConfiguration.getRegions().values()) {
            if (region.contains(location)) {
                return Optional.of(region);
            }
        }
        return Optional.empty();
    }

    public List<Region> getRegionsAt(Location location) {
        List<Region> regionsFound = new ArrayList<>();
        for (Region region : regionConfiguration.getRegions().values()) {
            if (region.contains(location)) {
                regionsFound.add(region);
            }
        }
        return regionsFound;
    }

    public Optional<Region> getRegion(String id) {
        Region region = regionConfiguration.getRegions().get(id.toLowerCase());
        return Optional.ofNullable(region);
    }


    public void checkAllPlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            checkPlayerRegion(player);
        }
    }

    public List<Region> getAllRegions() {
        return regionConfiguration.getRegions().values().stream().toList();
    }

    public void checkPlayerRegion(Player player) {
        UUID playerId = player.getUniqueId();

        List<String> lastRegionIds = CachePlayersInRegion.getPlayerRegions(playerId);

        List<Region> currentRegions = getRegionsAt(player.getLocation());
        List<String> currentRegionIds = currentRegions.stream()
                .map(Region::getId)
                .collect(Collectors.toList());

        List<String> enteredRegionIds = currentRegionIds.stream()
                .filter(id -> !lastRegionIds.contains(id))
                .toList();

        List<String> leftRegionIds = lastRegionIds.stream()
                .filter(id -> !currentRegionIds.contains(id))
                .toList();

        for (String enteredId : enteredRegionIds) {
            Optional<Region> region = getRegion(enteredId);
            region.ifPresent(r -> Bukkit.getScheduler().runTask(plugin, () -> {
                Bukkit.getPluginManager().callEvent(new RegionEnterEvent(player, r));
            }));
        }

        for (String leftId : leftRegionIds) {
            Optional<Region> region = getRegion(leftId);
            region.ifPresent(r -> Bukkit.getScheduler().runTask(plugin, () -> {
                Bukkit.getPluginManager().callEvent(new RegionLeaveEvent(player, r));
            }));
        }
        CachePlayersInRegion.setPlayerRegions(playerId, currentRegionIds);
    }
}
