package brcomkassin.dungeonsCrates.crate.animation;

import org.bukkit.configuration.ConfigurationSection;


public record AnimationConfig(
        String type,
        ConfigurationSection common,
        ConfigurationSection options
) {
    public static AnimationConfig fromSection(ConfigurationSection section) {
        return new AnimationConfig(
                section.getString("type", "UNKNOWN").toUpperCase(),
                section.getConfigurationSection("common"),
                section.getConfigurationSection("options")
        );
    }
}
