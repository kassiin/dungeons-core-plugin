package brcomkassin.commons.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.ChatColor;

public class ComponentUtility {

    private ComponentUtility() {
    }

    public static Component formatName(String rawName) {
        String legacyTranslated = ChatColor.translateAlternateColorCodes('&', rawName);
        return MiniMessage.miniMessage().deserialize(legacyTranslated);
    }

}
