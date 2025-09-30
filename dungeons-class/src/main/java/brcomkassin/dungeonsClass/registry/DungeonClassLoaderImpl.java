package brcomkassin.dungeonsClass.registry;

import brcomkassin.commons.utils.Config;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.internal.DungeonClassProvider;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.Set;

public class DungeonClassLoaderImpl implements DungeonClassLoader {

    private final FileConfiguration config;
    private final Set<DungeonClass> registeredClasses;

    public DungeonClassLoaderImpl(JavaPlugin plugin, DungeonClassProvider provider) {
        this.config = new Config(plugin, "classes/classes.yml");
        this.registeredClasses = provider.getRegisteredClasses();
    }

    @Override
    public void loadClasses() {
        ConfigurationSection classesSection = config.getConfigurationSection("classes");
        if (classesSection == null) return;

        for (String className : classesSection.getKeys(false)) {
            DungeonClass dungeonClass = new DungeonClass(className);

            ConfigurationSection attrSection = classesSection.getConfigurationSection(className + ".attributes");
            if (attrSection != null) {
                for (String attr : attrSection.getKeys(false)) {
                    double value = attrSection.getDouble(attr, 0);
                    // dungeonClass.addAttribute(attr, value); // adiciona atributos se necessário
                }
            }

            registeredClasses.add(dungeonClass);
            KColoredLogger.info("&aClasse registrada: &6%s".formatted(className));
        }
    }
}

