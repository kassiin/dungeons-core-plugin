package brcomkassin.dungeonsCore;

import brcomkassin.dungeonsAttributes.AttributeType;
import brcomkassin.dungeonsAttributes.api.AttributeAPI;
import brcomkassin.dungeonstranslator.api.TranslatorAPI;
import org.bukkit.entity.Player;
import java.util.Map;

public class Example {

    public void exampleTranslatorAPI(Player player) {
        TranslatorAPI attributesTranslator = DungeonsCorePlugin.translatorAPI(DungeonsCorePlugin.ATTRIBUTES_PREFIX);
        TranslatorAPI translatorAPI = DungeonsCorePlugin.translatorAPI(DungeonsCorePlugin.TRANSLATOR_PREFIX);
        TranslatorAPI weaponTranslator = DungeonsCorePlugin.translatorAPI(DungeonsCorePlugin.WEAPON_PREFIX);

        String message = weaponTranslator.getMessage(player, "events.join-server");
        player.sendMessage(message);
    }

    public void exampleAttributeAPI(Player player) {
        AttributeAPI attributeAPI = DungeonsCorePlugin.attributeAPI();

        attributeAPI.set(player, AttributeType.MAX_HEALTH, 20);
        attributeAPI.add(player, AttributeType.MAX_HEALTH, 10);

        double value = attributeAPI.getValue(player, AttributeType.MAX_HEALTH);

        TranslatorAPI translatorAPI = DungeonsCorePlugin.translatorAPI(DungeonsCorePlugin.ATTRIBUTES_PREFIX);

        Map<String, Double> placeholder = Map.of("%value%", value);
        player.sendMessage(translatorAPI.getMessage(player, "attributes.health", placeholder));
    }

}
