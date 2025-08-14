package brcomkassin.dungeonWeapons.ability;

import brcomkassin.commons.utils.MeteorFall;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class MeteorFallAbility extends WeaponAbility {

    @Override
    public void execute(AbilityContext context) {
        Player player = context.player();
        Location location = context.location();

        if (location == null) {
            location = context.target().getLocation();
        }
        new MeteorFall(player.getWorld(), location, player, context.damage()).runTaskTimer(DungeonWeaponsModule.getPlugin(), 0L, 1L);
    }

    @Override
    public String getId() {
        return "Meteor-Fall";
    }

    @Override
    public String getDisplayName() {
        return "Meteor_Fall";
    }

    @Override
    public double damage() {
        return 30;
    }

}