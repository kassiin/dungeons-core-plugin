package brcomkassin.commons.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ComponentUtility {

    private ComponentUtility() {
    }

    public static Component formatName(String rawName) {
        String legacyTranslated = ChatColor.translateAlternateColorCodes('&', rawName);
        return MiniMessage.miniMessage().deserialize(legacyTranslated);
    }

    public static Component parsePlaceholders(String rawMessage, Map<String, Component> placeholders) {
        TagResolver.Builder resolver = TagResolver.builder();

        placeholders.forEach((key, value) -> {
            resolver.resolver(Placeholder.component(key, value));
        });

        return MiniMessage.miniMessage().deserialize(rawMessage, resolver.build());
    }

}
