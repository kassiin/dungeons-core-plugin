package brcomkassin.dungeonsDungeon.dungeon;

import brcomkassin.dungeonsDungeon.dungeon.enemies.EnemySpawner;
import org.bukkit.Location;

import java.util.List;

public class Round {
    private final List<EnemySpawner> enemies;

    public Round(List<EnemySpawner> enemies) {
        this.enemies = enemies;
    }

    public void start(Location spawnLoc) {
        enemies.forEach(spawner -> spawner.spawn(spawnLoc));
    }

}

