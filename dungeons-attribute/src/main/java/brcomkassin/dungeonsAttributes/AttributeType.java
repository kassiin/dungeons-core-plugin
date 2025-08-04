package brcomkassin.dungeonsAttributes;

import lombok.Getter;
import org.bukkit.attribute.Attribute;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

@Getter
public enum AttributeType {

    MAX_HEALTH("maxHealth", Attribute.MAX_HEALTH),
    STRENGTH("strength", Attribute.ATTACK_DAMAGE);

    private String name;
    private Attribute attribute;

    AttributeType(String name, Attribute attribute) {
        this.attribute = attribute;
        this.name = name;
    }

    public static @Nullable AttributeType fromString(String input) {
        return Arrays.stream(values())
                .filter(type -> type.name.equalsIgnoreCase(input) || type.name().equalsIgnoreCase(input))
                .findFirst()
                .orElse(null);
    }

}
