package brcomkassin.dungeonsDungeon.dungeon.enemies;

import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

public class CustomEnemySpawner implements EnemySpawner {

    private final CustomEnemy enemy;

    public CustomEnemySpawner(CustomEnemy enemy) {
        this.enemy = enemy;
    }

    @Override
    public LivingEntity spawn(Location loc) {
        LivingEntity entity = (LivingEntity) loc.getWorld().spawnEntity(loc, EntityType.ZOMBIE);
        entity.customName(Component.text(enemy.getDisplayName()));
        entity.getAttribute(Attribute.MAX_HEALTH).setBaseValue(enemy.getHealth());
        entity.setHealth(enemy.getHealth());
        return entity;
    }

}
