package brcomkassin.dungeonWeapons;

import brcomkassin.commons.utils.ComponentTemplateParser;
import brcomkassin.commons.utils.KGradient;
import brcomkassin.commons.utils.KMessageText;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonstranslator.api.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

public final class DungeonMessages {

    private static final KGradient.Palette SUCCESS_PALETTE = KGradient.Greens.NEON;
    private static final KGradient.Palette ERROR_PALETTE = KGradient.Reds.SCARLET;
    private static final KGradient.Palette INFO_PALETTE = KGradient.BluesAndCyans.OCEAN;

    private static final KGradient.Palette ABILITY_PALETTE = KGradient.YellowsAndGolds.GOLD;

    private DungeonMessages() {
    }

    public static Component error(String message) {
        return KMessageText.create()
                .text("✖ ").color(ERROR_PALETTE.start()).bold()
                .text(message).color(ERROR_PALETTE.end())
                .build();
    }

    public static Component giveWeaponSuccess(Weapon weapon) {
        return KMessageText.create()
                .text("✔ ").color(SUCCESS_PALETTE.start()).bold()
                .text("Você recebeu ").color(SUCCESS_PALETTE.end())
                .text(weapon.getDisplayName())
                .text(" com sucesso!").color(SUCCESS_PALETTE.end())
                .build();
    }

    public static Component abilitySuccess(TranslatorPrefix prefix, Player player, String actionTranslated, String abilityName, Weapon weapon) {
        String raw = TranslatorAPI.of(prefix).getMessage(player, "weapon-command.ability-added");

        Component weaponName = weapon.getDisplayName();

        List<Component> parsed = new ComponentTemplateParser(raw)
                .parse(
                        Map.of("weapon", weaponName),
                        Map.of(
                                "action", actionTranslated,
                                "ability", abilityName
                        ),
                        INFO_PALETTE.end()
                );

        KMessageText message = KMessageText.create()
                .text("✔ ").color(SUCCESS_PALETTE.start()).bold();

        for (Component part : parsed) {
            message.text(part);
        }
        return message.build();
    }

}
