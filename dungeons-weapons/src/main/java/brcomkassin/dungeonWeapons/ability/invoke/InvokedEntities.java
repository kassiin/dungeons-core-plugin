package brcomkassin.dungeonWeapons.ability.invoke;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class InvokedEntities {

    private String name;
    private double health;
    private double damage;
    private EntityType entityType;

    public List<Entity> summonEntities(Player player) {
        List<Entity> entities = new ArrayList<>();

        for (double angle = 0; angle < 2 * Math.PI; angle += 1.57) {
            double x = Math.cos(angle) * 3;
            double z = Math.sin(angle) * 3;
            Entity entity = player.getWorld().spawnEntity(new Location(player.getWorld(), x, 1, z), entityType);
            entity.setCustomName(name);
            entity.setCustomNameVisible(true);
            entities.add(entity);
        }
        return entities;
    }

}
