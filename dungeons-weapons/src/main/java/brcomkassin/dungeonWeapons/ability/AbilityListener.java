package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.ModelEngineAnimationCache;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AbilityListener implements Listener {

    @EventHandler
    public void bloodBoundBarrierAbility(EntityDamageByEntityEvent event) {
//        if (!(event.getDamager() instanceof LivingEntity)) return;
//        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
//
//        if (event.getEntity() instanceof Player target) {
//            ModeledEntity modeledEntity = ModelEngineAnimationCache.get(target.getUniqueId());
//
//            if (modeledEntity == null) return;
//            Optional<ActiveModel> optionalActiveModel = ModelEngineHandler.activeModel(modeledEntity, "bloodbound_barrier");
//
//            if (optionalActiveModel.isEmpty()) return;
//
//            ActiveModel activeModel = optionalActiveModel.get();
//            AnimationHandler animationHandler = activeModel.getAnimationHandler();
//            animationHandler.playAnimation("hit", 0.3, 0.3, 0.3, false);
//            target.sendMessage("&cVocê foi atingido e o escudo te protegeu!");
//
//            int r = 212;
//            int g = 45;
//            int b = 27;
//
//            Bukkit.getScheduler().runTaskLater(DungeonWeaponsModule.getPlugin(), () -> {
//                Particle.DustOptions dustOptions = new Particle.DustOptions(
//                        Color.fromRGB(r, g, b), 1);
//                KTrigUtils.spawnCircleParticles(target.getLocation(), 0.5, 20, dustOptions);
//            }, 1);
//
//            Bukkit.getScheduler().runTaskLater(DungeonWeaponsModule.getPlugin(), () -> {
//                Particle.DustOptions dustOptions = new Particle.DustOptions(
//                        Color.fromRGB(r + 10, g + 10, b + 10), 1);
//
//                KTrigUtils.spawnCircleParticles(target.getLocation(), 0.9, 35, dustOptions);
//            }, 3);
//
//            Bukkit.getScheduler().runTaskLater(DungeonWeaponsModule.getPlugin(), () -> {
//                Particle.DustOptions dustOptions = new Particle.DustOptions(
//                        Color.fromRGB(r + 20, g + 20, b + 20), 1);
//                KTrigUtils.spawnCircleParticles(target.getLocation(), 1.2, 60, dustOptions);
//                activeModel.getAnimationHandler().playAnimation("idle_bloodbound_barrier", 0.3, 0.3, 0.3, true);
//            }, 5);
//            event.setDamage(event.getDamage() - 5);
//        }
    }

    private final Map<UUID, Double> rotationAngles = new HashMap<>();
    private final Map<UUID, Entity> entityMap = new HashMap<>();
    private final int points = 40;
    private final double radius = 1.5;
    private final Particle.DustOptions dustOptions =
            new Particle.DustOptions(Color.fromRGB(0, 165, 255), 1);

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
//        Player player = event.getPlayer();
//
//        if (!ModelEngineAnimationCache.contains(player.getUniqueId())) return;
//
//        if (!entityMap.containsKey(player.getUniqueId())) {
//            ItemDisplay display = (ItemDisplay) player.getWorld().spawnEntity(player.getLocation(), EntityType.ITEM_DISPLAY);
//            display.setItemStack(new ItemStack(Material.TOTEM_OF_UNDYING));
//            entityMap.put(player.getUniqueId(), display);
//
//            Bukkit.getScheduler().runTaskLater(DungeonWeaponsModule.getPlugin(), () -> {
//                entityMap.remove(player.getUniqueId());
//                display.remove();
//            }, 20 * 10);
//        }
//
//        double time = rotationAngles.getOrDefault(player.getUniqueId(), 0.0);
//        time += Math.toRadians(10);
//        rotationAngles.put(player.getUniqueId(), time);
//
//        spawnVerticalRing(player, time);
    }

    private void spawnVerticalRing(Player player, double time) {
        Location baseLoc = player.getLocation().clone();

        Entity entity = entityMap.get(player.getUniqueId());

        for (int i = 0; i < points; i++) {
            double theta = (2 * Math.PI / points) * i;

            double y = radius * Math.cos(theta) + 1;
            double z = radius * Math.sin(theta);

            Vector vec = new Vector(0, y, z);

            vec.rotateAroundY(time);
            entity.teleportAsync(player.getLocation());
            Location loc = baseLoc.clone().add(vec);

            player.getWorld().spawnParticle(
                    Particle.DUST,
                    loc,
                    0,
                    0, 0, 0,
                    0,
                    dustOptions
            );
        }
    }
}
