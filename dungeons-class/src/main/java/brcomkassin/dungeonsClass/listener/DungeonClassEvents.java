package brcomkassin.dungeonsClass.listener;

import brcomkassin.commons.utils.KDecimalFormatUtil;
import brcomkassin.dungeonsClass.DungeonsClassModule;
import brcomkassin.dungeonsClass.data.model.MemberClass;
import brcomkassin.dungeonsClass.data.service.DungeonClassService;
import brcomkassin.dungeonsClass.internal.DungeonClassProvider;
import org.bukkit.*;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class DungeonClassEvents implements Listener {
    private final JavaPlugin plugin;
    private final DungeonClassService classService;

    public DungeonClassEvents(JavaPlugin plugin, DungeonClassService classService) {
        this.plugin = plugin;
        this.classService = classService;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        Optional<MemberClass> optional = classService.createMemberClass(player.getUniqueId());
        optional.ifPresent(member -> {
            player.sendMessage("§eSua classe atual: §f" + member.getDungeonClass().getName());

            List<MemberClass> members = classService.getMembers(member.getDungeonClass());
            player.sendMessage("§eMembros da sua classe: ");
            for (MemberClass memberClass : members) {
                OfflinePlayer p = Bukkit.getOfflinePlayer(memberClass.getId());
                if (p.getName() != null) {
                    player.sendMessage(" §7- " + p.getName());
                }
            }
            player.sendMessage("§eQuantidade de membros: §f" + members.size());
        });
    }

    @EventHandler
    public void damage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;

        double damage = event.getDamage();

        if (damage > 0) {
            Location baseLocation = entity.getLocation().add(0, 1.3, 0);

            Vector up = new Vector(0, 1, 0);
            Vector direction = entity.getLocation().getDirection();
            Vector right = direction.crossProduct(up).normalize();

            Location spawnLocation = baseLocation.clone().add(right.multiply(0.5));
            TextDisplay textDisplay = (TextDisplay) entity.getWorld().spawnEntity(spawnLocation, EntityType.TEXT_DISPLAY);

            textDisplay.setText("§4§l🗡 §f" + KDecimalFormatUtil.format(damage));
            Transformation transformation = textDisplay.getTransformation();
            transformation.getScale().set(1.5f, 1.5f, 1.5f);
            textDisplay.setTransformation(transformation);
            textDisplay.setBillboard(Display.Billboard.CENTER);
            textDisplay.setBackgroundColor(Color.fromARGB(170, 0, 0, 0));
            textDisplay.setAlignment(TextDisplay.TextAlignment.CENTER);
            textDisplay.getPersistentDataContainer().set(new NamespacedKey(plugin, "text_display"), PersistentDataType.STRING, "blood_effect");

            for (int i = 0; i < 2; i++) {
                entity.getWorld().spawnParticle(Particle.BLOCK, entity.getLocation().add(0, 0.9, 0), 30,
                        0.3, 0.3, 0.3,
                        0.5,
                        Material.REDSTONE_BLOCK.createBlockData());
            }

            AtomicInteger ticks = new AtomicInteger();

            Bukkit.getRegionScheduler().runAtFixedRate(plugin, textDisplay.getLocation(), task -> {
                if (ticks.get() >= 20 || textDisplay.isDead() || !textDisplay.isValid()) {
                    textDisplay.remove();
                    task.cancel();
                    return;
                }

                Location currentLoc = textDisplay.getLocation();
                currentLoc.add(0, 0.05, 0);
                textDisplay.teleportAsync(currentLoc);
                ticks.incrementAndGet();
            }, 1, 1);
        }
    }
}


