package brcomkassin.dungeonsForge.forge;

import brcomkassin.commons.utils.Config;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsForge.DungeonsForgeModule;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class ForgeConfiguration {

    private final Config config;

    public ForgeConfiguration() {
        this.config = new Config(DungeonsForgeModule.getPlugin(), "forges.yml");
    }

    public Map<String, Forge> load() {
        Map<String, Forge> loaded = new HashMap<>();

        ConfigurationSection forgesSection = config.getConfigurationSection("forges");

        if (forgesSection == null) return loaded;

        for (String forgeId : forgesSection.getKeys(false)) {
            ConfigurationSection forgeSec = forgesSection.getConfigurationSection(forgeId);

            if (forgeSec == null) continue;
            ConfigurationSection locSec = forgeSec.getConfigurationSection("location");

            if (locSec == null) {
                KColoredLogger.error("Forja '" + forgeId + "' sem seção 'location'. Ignorando.");
                continue;
            }

            String worldName = locSec.getString("world");
            if (worldName == null) {
                KColoredLogger.error("Forja '" + forgeId + "' sem world configurado. Ignorando.");
                continue;
            }

            World world = Bukkit.getServer().getWorld(worldName);
            if (world == null) {
                KColoredLogger.error("Mundo '" + worldName + "' não encontrado para a forja '" + forgeId + "'.");
                continue;
            }
            double x = locSec.getDouble("x", Double.NaN);
            double y = locSec.getDouble("y", Double.NaN);
            double z = locSec.getDouble("z", Double.NaN);
            if (Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z)) {
                KColoredLogger.error("Coordenadas inválidas para a forja '" + forgeId + "'. Ignorando.");
                continue;
            }

            Location forgeLocation = new Location(world, x, y, z);
            Forge forge = new Forge(forgeId, forgeLocation);
            ConfigurationSection refSec = forgeSec.getConfigurationSection("reference-point");

            if (refSec != null) {
                for (String pointId : refSec.getKeys(false)) {
                    ConfigurationSection pointSec = refSec.getConfigurationSection(pointId);

                    if (pointSec == null) continue;

                    double px = pointSec.getDouble("x", Double.NaN);
                    double py = pointSec.getDouble("y", Double.NaN);
                    double pz = pointSec.getDouble("z", Double.NaN);
                    if (Double.isNaN(px) || Double.isNaN(py) || Double.isNaN(pz)) {
                        KColoredLogger.error("Ponto '" + pointId + "' da forja '" + forgeId + "' com coordenadas inválidas. Ignorando.");
                        continue;
                    }
                    String indexStr = pointId.replace("point-", "");
                    try {
                        int index = Integer.parseInt(indexStr);
                        if (index < 1 || index > 4) {
                            KColoredLogger.error("Índice de ponto fora do intervalo (1..4): " + index + " na forja " + forgeId);
                            continue;
                        }
                        Location pointLoc = new Location(world, px, py, pz);
                        forge.setPoint(index, pointLoc);
                    } catch (NumberFormatException ex) {
                        KColoredLogger.error("Ponto de referência '" + pointId + "' da forja '" + forgeId + "' tem um formato inválido.");
                    }
                }
            }
            loaded.put(forgeId, forge);
        }
        return loaded;
    }

    public void saveForge(Forge forge) {
        try {
            if (forge == null || forge.getLocation() == null || forge.getLocation().getWorld() == null) {
                KColoredLogger.error("Tentativa de salvar forge inválida.");
                return;
            }
            writeForgeToConfig(forge);
        } catch (Exception ex) {
            KColoredLogger.error("Não foi possível salvar forge " + forge.getName() + ": " + ex.getMessage());
        }
    }

    public void saveAll(Collection<Forge> forges) {
        try {
            config.set("forges", null);

            for (Forge forge : forges) {
                String path = "forges." + forge.getName();
                Location loc = forge.getLocation();
                if (loc == null || loc.getWorld() == null) continue;

                config.set(path + ".location.world", loc.getWorld().getName());
                config.set(path + ".location.x", loc.getX());
                config.set(path + ".location.y", loc.getY());
                config.set(path + ".location.z", loc.getZ());

                forge.getPoints().forEach((idx, p) -> {
                    if (p != null && p.getWorld() != null) {
                        String refPath = path + ".reference-point.point-" + idx;
                        config.set(refPath + ".x", p.getX());
                        config.set(refPath + ".y", p.getY());
                        config.set(refPath + ".z", p.getZ());
                    }
                });
            }
            config.saveConfig();
        } catch (Exception ex) {
            KColoredLogger.error("Não foi possível salvar o arquivo forges.yml: " + ex.getMessage());
        }
    }

    private void writeForgeToConfig(Forge forge) {
        String path = "forges." + forge.getName();
        Location loc = forge.getLocation();

        config.set(path, null);
        config.set(path + ".location.world", loc.getWorld().getName());
        config.set(path + ".location.x", loc.getX());
        config.set(path + ".location.y", loc.getY());
        config.set(path + ".location.z", loc.getZ());

        KColoredLogger.info("==================================");

        var points = forge.getPoints();

        if (points != null && !points.isEmpty()) {

            for (Map.Entry<Integer, Location> entry : points.entrySet()) {
                int idx = entry.getKey();
                if (idx < 1 || idx > 4) continue;
                Location p = entry.getValue();
                if (p == null || p.getWorld() == null) continue;

                String refPath = path + ".reference-point.point-" + idx;
                config.set(refPath + ".x", p.getX());
                config.set(refPath + ".y", p.getY());
                config.set(refPath + ".z", p.getZ());

                KColoredLogger.info("[YML]Salvando ponto: " + idx);
            }
            KColoredLogger.info("Quantidade de pontos salvos: " + forge.getOccupiedPoints().size());
        }
        config.saveConfig();
        KColoredLogger.info("==================================");
    }
}
