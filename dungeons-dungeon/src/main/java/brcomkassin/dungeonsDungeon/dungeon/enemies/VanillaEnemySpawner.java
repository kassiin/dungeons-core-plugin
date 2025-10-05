package brcomkassin.dungeonsDungeon.dungeon.enemies;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

public class VanillaEnemySpawner implements EnemySpawner {
    private final EntityType type;

    public VanillaEnemySpawner(EntityType type) {
        this.type = type;
    }

    @Override
    public LivingEntity spawn(Location loc) {
        return (LivingEntity) loc.getWorld().spawnEntity(loc, type);
    }

}
