package brcomkassin.dungeonsDungeon.dungeon.enemies;

import lombok.Data;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Data
public class CustomEnemy {

    public enum EnemyType {
        VANILLA,
        CUSTOM,
        MYTHICMOB
    }

    private final String id;
    private final EnemyType type;
    private final String displayName;
    private final double health;
    private final double speed;
    private final double damage;
    private final List<ItemStack> armorContents;
    private final Map<String, String> messages;

    public CustomEnemy(String id,
                       EnemyType type,
                       String displayName,
                       double health,
                       double speed,
                       double damage,
                       List<ItemStack> armorContents,
                       Map<String, String> messages) {
        this.id = id;
        this.type = type;
        this.displayName = displayName;
        this.health = health;
        this.speed = speed;
        this.damage = damage;
        this.armorContents = armorContents;
        this.messages = messages;
    }

    public Optional<String> getMessage(String key) {
        return Optional.ofNullable(messages.get(key));
    }

    public EnemySpawner toSpawner() {
        return switch (type) {
            case VANILLA -> new VanillaEnemySpawner(EntityType.valueOf(id));
            case CUSTOM -> new CustomEnemySpawner(this);
            case MYTHICMOB -> new MythicEnemySpawner(id);
        };
    }

    @Override
    public String toString() {
        return "CustomEnemy{" +
                "id='" + id + '\'' +
                ", type=" + type +
                ", displayName='" + displayName + '\'' +
                ", health=" + health +
                ", speed=" + speed +
                ", damage=" + damage +
                ", armorContents=" + armorContents +
                ", messages=" + messages +
                '}';
    }

}