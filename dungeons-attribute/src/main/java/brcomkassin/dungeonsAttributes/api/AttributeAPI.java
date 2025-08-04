package brcomkassin.dungeonsAttributes.api;

import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonsAttributes.AttributeType;
import brcomkassin.dungeonsAttributes.DungeonsAttributesModule;
import brcomkassin.dungeonstranslator.api.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AttributeAPI {

    private final TranslatorPrefix PREFIX = DungeonsAttributesModule.getPrefix();
    private static final AttributeAPI instance = new AttributeAPI();

    public static AttributeAPI of() {
        return instance;
    }

    public void set(Player player, AttributeType type, double value) {
        AttributeInstance attribute = player.getAttribute(type.getAttribute());

        if (attribute == null) {
            KMessage.Chat.send(player, TranslatorAPI.of(PREFIX).getMessage(player, "attribute-not-found"));
            return;
        }

        attribute.setBaseValue(value);
    }

    public void add(Player player, AttributeType type, double value) {
        AttributeInstance attribute = player.getAttribute(type.getAttribute());

        if (attribute == null) {
            KMessage.Chat.send(player, TranslatorAPI.of(PREFIX).getMessage(player, "attribute-not-found"));
            return;
        }
        attribute.setBaseValue(attribute.getBaseValue() + value);
    }


    public void reset(Player player, AttributeType type) {
        AttributeInstance attribute = player.getAttribute(type.getAttribute());

        if (attribute == null) {
            KMessage.Chat.send(player, TranslatorAPI.of(PREFIX).getMessage(player, "attribute-not-found"));
            return;
        }
        attribute.setBaseValue(attribute.getDefaultValue());
    }

    /**
     * Retorna o valor base do atributo do jogador, ou 0.0 se não existir.
     */
    public double getValue(Player player, AttributeType type) {
        AttributeInstance attribute = player.getAttribute(type.getAttribute());
        return attribute != null ? attribute.getBaseValue() : 0.0;
    }

    /**
     * Retorna a instância crua do atributo do jogador.
     * Pode ser null se o atributo não for suportado.
     */
    public @Nullable AttributeInstance getInstance(Player player, AttributeType type) {
        return player.getAttribute(type.getAttribute());
    }

}
