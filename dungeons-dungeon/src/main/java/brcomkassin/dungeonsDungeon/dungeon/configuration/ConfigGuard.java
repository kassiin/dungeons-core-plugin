package brcomkassin.dungeonsDungeon.dungeon.configuration;

import brcomkassin.commons.utils.KColoredLogger;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Objects;

public final class ConfigGuard {

    public static ConfigurationSection getSectionOrWarn(ConfigurationSection parent, String path) {
        ConfigurationSection section = parent.getConfigurationSection(path);
        if (section == null) {
            String fullPath = Objects.requireNonNull(parent.getCurrentPath()).isEmpty() ? path : parent.getCurrentPath() + "." + path;
            KColoredLogger.info("&6Required configuration section '" + fullPath + "' &6not found in " + parent.getName() + "&6.");
            return null;
        }
        return section;
    }

    private ConfigGuard() {
    }
}
