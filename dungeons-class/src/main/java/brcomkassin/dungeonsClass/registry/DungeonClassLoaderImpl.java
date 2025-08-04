package brcomkassin.dungeonsClass.registry;

import brcomkassin.commons.utils.Config;
import brcomkassin.dungeonsClass.internal.DungeonClassProvider;
import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.internal.manager.DungeonClassManager;
import brcomkassin.commons.utils.KColoredLogger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class DungeonClassLoaderImpl implements DungeonClassLoader {

    private final FileConfiguration config;
    private final DungeonClassManager manager;

    public DungeonClassLoaderImpl(JavaPlugin plugin, DungeonClassProvider provider) {
        this.config = new Config(plugin, "classes.yml");
        this.manager = provider.getDungeonClassManager();
    }

    @Override
    public void loadClasses() {
        ConfigurationSection classesSection = config.getConfigurationSection("classes");
        if (classesSection == null) {
            KColoredLogger.info("&4Seção 'classes' não encontrada no config.yml");
            return;
        }

        classesSection.getKeys(false).forEach(className -> {
            ConfigurationSection attributesSection = classesSection.getConfigurationSection(className + ".attributes");
            if (attributesSection == null) {
                KColoredLogger.info("&4Classe %s não possui seção 'attributes'".formatted(className));
                return;
            }


            DungeonClass dungeonClass = new DungeonClass(className);

            for (String attributeKey : attributesSection.getKeys(false)) {

                double value = attributesSection.getDouble(attributeKey);


                KColoredLogger.info("&aAtributo %s adicionado à classe &6%s".formatted(attributeKey, className));
            }

            manager.saveClass(dungeonClass);
        });
    }
}
