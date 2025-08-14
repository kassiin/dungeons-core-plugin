package brcomkassin.dungeonWeapons.ability;

import brcomkassin.commons.utils.KTrigUtils;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public class RepulsionWaveAbility extends WeaponAbility {

    @Override
    public void execute(AbilityContext context) {
        Player player = context.player();
        WeaponParticleMetadata particleMetadata = context.weapon().getParticleMetadata();
        Particle.DustOptions dustOptions = new Particle.DustOptions(particleMetadata.getColor(), particleMetadata.getSize());
        KTrigUtils.spawnCircleParticles(player.getLocation().add(0, 0.4, 0), 3, 50, dustOptions);

        List<LivingEntity> nearbyEntities = player.getNearbyEntities(4, 3, 4).stream()
                .filter(e -> e instanceof LivingEntity)
                .map(e -> (LivingEntity) e)
                .filter(entity -> !entity.equals(player))
                .filter(entity -> entity.getType() != EntityType.TEXT_DISPLAY)
                .filter(entity -> entity.getType() != EntityType.BLOCK_DISPLAY)
                .filter(entity -> entity.getType() != EntityType.ITEM_DISPLAY)
                .toList();

        if (nearbyEntities.isEmpty()) return;

        impulse(player, nearbyEntities, context.damage());

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ >= 25 || nearbyEntities.stream().allMatch(Entity::isDead)) {
                    cancel();
                    return;
                }

                nearbyEntities.forEach(entity -> {
                    if (entity.isValid() && !entity.isDead()) {
                        entity.getWorld().spawnParticle(
                                Particle.DUST,
                                entity.getLocation().add(0, 1, 0),
                                5,
                                dustOptions
                        );
                    }
                });
            }
        }.runTaskTimer(DungeonWeaponsModule.getPlugin(), 1L, 3L);
    }

    @Override
    public String getId() {
        return "Repulsion-Wave";
    }

    @Override
    public String getDisplayName() {
        return "Repulsion_Wave";
    }

    private void impulse(Player player, List<LivingEntity> entities, double damage) {
        for (LivingEntity entity : entities) {
            Vector playerToEntity = entity.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
            playerToEntity.setY(0.7);
            Vector impulseDirection = playerToEntity.multiply(2);
            entity.setVelocity(impulseDirection);
            entity.damage(damage, player);
        }
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }

    @Override
    public double damage() {
        return 8;
    }
}
