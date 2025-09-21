package brcomkassin.commons.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ComponentTemplateParser {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("%(\\w+)%");

    private final String template;

    public ComponentTemplateParser(String template) {
        this.template = template;
    }

    public List<Component> parse(Map<String, Component> components, Map<String, String> strings, Color defaultColor) {
        List<Component> result = new ArrayList<>();
        int index = 0;
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);


        TextColor color = TextColor.color(
                defaultColor.getRed(),
                defaultColor.getGreen(),
                defaultColor.getBlue());

        while (matcher.find()) {
            if (matcher.start() > index) {
                String literal = template.substring(index, matcher.start());

                result.add(Component.text(literal).color(color));
            }
            String key = matcher.group(1);
            if (components.containsKey(key)) {
                result.add(components.get(key));
            } else if (strings.containsKey(key)) {
                result.add(Component.text(strings.get(key)).color(color));
            } else {
                result.add(Component.text(matcher.group()).color(color));
            }

            index = matcher.end();
        }

        if (index < template.length()) {
            result.add(Component.text(template.substring(index)).color(color));
        }

        return result;
    }

}

