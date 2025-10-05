package brcomkassin.dungeonsDungeon.dungeon.enemies.factory;

import brcomkassin.dungeonsDungeon.dungeon.enemies.CustomEnemy;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public class EnemyFactory {

    public CustomEnemy createEnemy(ConfigurationSection enemiesConfig, String enemyId) {
        if (enemyId.toUpperCase().startsWith("MYTHICMOB:")) {
            String mobName = enemyId.split(":", 2)[1];
            return new CustomEnemy(
                    mobName,
                    CustomEnemy.EnemyType.MYTHICMOB,
                    mobName,
                    -1,
                    -1,
                    -1,
                    Collections.emptyList(),
                    Map.of()
            );
        }
        if (enemiesConfig != null) {
            enemyId = enemyId.split(":", 2)[1];
            ConfigurationSection section = enemiesConfig.getConfigurationSection(enemyId);
            String displayName = section.getString("display-name", enemyId);
            double health = section.getDouble("health", 20);
            double speed = section.getDouble("speed", 0.25);
            double damage = section.getDouble("damage", 2);

            List<ItemStack> armor = section.getStringList("armor-contents").stream()
                    .map(Material::matchMaterial)
                    .filter(Objects::nonNull)
                    .map(ItemStack::new)
                    .collect(Collectors.toList());

            Map<String, String> messages = new HashMap<>();
            ConfigurationSection msgSection = section.getConfigurationSection("messages");
            if (msgSection != null) {
                for (String key : msgSection.getKeys(false)) {
                    messages.put(key, msgSection.getString(key));
                }
            }

            return new CustomEnemy(
                    enemyId,
                    CustomEnemy.EnemyType.CUSTOM,
                    displayName,
                    health,
                    speed,
                    damage,
                    armor,
                    messages
            );
        }
        enemyId = enemyId.split(":", 2)[1];
        return new CustomEnemy(
                enemyId.toUpperCase(),
                CustomEnemy.EnemyType.VANILLA,
                enemyId,
                20,
                0.25,
                2,
                Collections.emptyList(),
                Map.of()
        );
    }
}
