package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class InvokeEntitiesAbility implements WeaponAbility {

    @Override
    public void execute(AbilityContext context) {
        Entity target = context.target();
        Player player = context.player();
        WeaponParticleMetadata particleMetadata = context.weapon().getParticleMetadata();
        Particle.DustOptions dustOptions = new Particle.DustOptions(particleMetadata.getColor(), particleMetadata.getSize());

    }

    @Override
    public String getId() {
        return "";
    }

    @Override
    public String getDisplayName() {
        return "";
    }

}
