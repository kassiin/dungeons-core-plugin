package brcomkassin.dungeonsDungeon.dungeon.enemies;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public interface EnemySpawner {
    LivingEntity spawn(Location loc);
}
