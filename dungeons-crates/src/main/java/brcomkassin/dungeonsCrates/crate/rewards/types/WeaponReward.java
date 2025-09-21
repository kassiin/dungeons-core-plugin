package brcomkassin.dungeonsCrates.crate.rewards.types;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KGradient;
import brcomkassin.commons.utils.KMessageText;
import brcomkassin.dungeonWeapons.DungeonMessages;
import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.registry.WeaponRegistry;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.rarity.RewardRarity;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import lombok.Data;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Data
public class WeaponReward implements Reward {
    private final String id;
    private final RewardRarity rarity;
    private final String displayName;
    private final ItemStack displayItem;
    private final String weaponId;
    private static final KGradient.Palette SUCCESS_PALETTE = KGradient.Greens.NEON;

    @Override
    public void give(Player player) {
        Weapon weapon = WeaponRegistry.create(weaponId);

        if (weapon == null) return;

        weapon.savePDC(player, false);

        player.sendMessage(
                KMessageText.create()
                        .text("✔ ").color(SUCCESS_PALETTE.start()).bold()
                        .text("Você recebeu a arma: ").color(KGradient.Greens.DIGITAL.start())
                        .text(weapon.getDisplayName())
                        .text(" com sucesso!").color(KGradient.Greens.DIGITAL.end())
                        .build()
        );
    }

}

