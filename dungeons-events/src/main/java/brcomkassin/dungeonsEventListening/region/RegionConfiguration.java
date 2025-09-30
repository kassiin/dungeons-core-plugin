package brcomkassin.dungeonsEventListening.region;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class RegionConfiguration {

    private final File regionsFile;
    @Getter
    private final Map<String, Region> regions;

    public RegionConfiguration(JavaPlugin plugin) {
        this.regionsFile = new File(plugin.getDataFolder(), "region/regions.yml");
        this.regions = new HashMap<>();
        loadRegions();
    }

    public void loadRegions() {
        if (!regionsFile.exists()) {
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(regionsFile);

        for (String id : config.getKeys(false)) {
            String worldName = config.getString(id + ".world");

            if (worldName == null) {
                Bukkit.getLogger().warning("Região '" + id + "' não possui um mundo definido e foi ignorada.");
                continue;
            }

            double pos1X = config.getDouble(id + ".pos1.x");
            double pos1Y = config.getDouble(id + ".pos1.y");
            double pos1Z = config.getDouble(id + ".pos1.z");

            double pos2X = config.getDouble(id + ".pos2.x");
            double pos2Y = config.getDouble(id + ".pos2.y");
            double pos2Z = config.getDouble(id + ".pos2.z");

            World world = Bukkit.getWorld(worldName);
            if (world == null) {
                Bukkit.getLogger().warning("Mundo '" + worldName + "' para a região '" + id + "' não existe e foi ignorada.");
                continue;
            }

            Location pos1 = new Location(world, pos1X, pos1Y, pos1Z);
            Location pos2 = new Location(world, pos2X, pos2Y, pos2Z);

            Region region = new Region(id, pos1, pos2);
            regions.put(id, region);
        }
    }

    public void saveRegions() {
        YamlConfiguration config = new YamlConfiguration();

        for (Region region : regions.values()) {
            String regionPath = region.getId().toLowerCase();

            config.set(regionPath + ".world", region.getWorldName());

            config.set(regionPath + ".pos1.x", region.getMinPoint().getX());
            config.set(regionPath + ".pos1.y", region.getMinPoint().getY());
            config.set(regionPath + ".pos1.z", region.getMinPoint().getZ());

            config.set(regionPath + ".pos2.x", region.getMaxPoint().getX());
            config.set(regionPath + ".pos2.y", region.getMaxPoint().getY());
            config.set(regionPath + ".pos2.z", region.getMaxPoint().getZ());
        }

        try {
            config.save(regionsFile);
        } catch (IOException e) {
            Bukkit.getLogger().severe("Não foi possível salvar as regiões!");
            e.printStackTrace();
        }
    }
}
