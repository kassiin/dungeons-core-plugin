package brcomkassin.dungeonsForge.forge.animation;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KGradient;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonsForge.forge.Forge;
import net.md_5.bungee.api.chat.hover.content.Item;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WeaponDisplayAnimation {

    private final Map<Location, ItemDisplay> activeDisplays = new HashMap<>();

    private final Map<Forge, List<ItemDisplay>> activeDisplaysByForge = new HashMap<>();

    public void animateAndPointToCenter(Location displayLocation, Forge forge, Weapon weapon) {
        Location spawnLocation = displayLocation.clone().add(0.5, 1.3, 0.5);
        ItemDisplay display = spawnLocation.getWorld().spawn(spawnLocation, ItemDisplay.class);
        display.setItemStack(weapon.getWeaponItem());

        Quaternionf baseRotation = new Quaternionf();

        Transformation transformation = display.getTransformation();

        transformation.getLeftRotation().set(baseRotation);
        transformation.getScale().set(0.8f, 0.8f, 0.8f);
        display.setTransformation(transformation);
        display.setGlowing(true);
        display.setGlowColorOverride(weapon.getParticleMetadata().getColor());
        display.setBrightness(new Display.Brightness(10, 10));
        display.setViewRange(0.5f);

        activeDisplays.put(displayLocation, display);
        activeDisplaysByForge.computeIfAbsent(forge, k -> new ArrayList<>()).add(display);

        new BukkitRunnable() {
            float angle = 0;

            @Override
            public void run() {
                if (display.isDead()) {
                    cancel();
                    return;
                }

                angle += 5f;
                if (angle >= 360) angle = 0;
                Quaternionf rotation = new Quaternionf();
                rotation.rotateY((float) Math.toRadians(angle));
                Transformation transformation = display.getTransformation();
                transformation.getLeftRotation().set(rotation);
                display.setTransformation(transformation);

                Location center = display.getLocation().clone().add(0, -0.8, 0);
                double radius = 0.4;

                for (int i = 0; i < 360; i += 36) {
                    double radians = Math.toRadians(i);
                    double x = center.getX() + Math.cos(radians) * radius;
                    double z = center.getZ() + Math.sin(radians) * radius;
                    double y = center.getY();

                    Location particleLoc = new Location(center.getWorld(), x, y, z);

                    float t = i / 360f;
                    Color color = lerpColor(KGradient.Pinks.AETHER.start(),
                            KGradient.BluesAndCyans.CRYSTAL.end(), t);

                    center.getWorld().spawnParticle(Particle.DUST, particleLoc,
                            1, new Particle.DustOptions(color, 1));
                }
            }
        }.runTaskTimer(DungeonWeaponsModule.getPlugin(), 1L, 1L);
    }


    public void removeDisplay(Location displayLocation) {
        ItemDisplay display = activeDisplays.get(displayLocation);
        if (display != null) {
            activeDisplays.remove(displayLocation);

            for (Map.Entry<Forge, List<ItemDisplay>> entry : activeDisplaysByForge.entrySet()) {
                if (entry.getValue().remove(display)) {
                    if (entry.getValue().isEmpty()) {
                        activeDisplaysByForge.remove(entry.getKey());
                    }
                    break;
                }
            }

            if (!display.isDead()) {
                display.remove();
            }
        }
    }

    public void removeAllDisplays(Forge forge) {
        List<ItemDisplay> displays = activeDisplaysByForge.remove(forge);
        if (displays != null) {
            displays.forEach(display -> {
                activeDisplays.values().removeIf(d -> d.equals(display));
                if (!display.isDead()) {
                    display.remove();
                }
            });
        }
    }

    public List<ItemDisplay> getDisplayByForge(Forge forge) {
        return activeDisplaysByForge.getOrDefault(forge, new ArrayList<>());
    }

    public Color lerpColor(Color start, Color end, float t) {
        int r = (int) (start.getRed() + t * (end.getRed() - start.getRed()));
        int g = (int) (start.getGreen() + t * (end.getGreen() - start.getGreen()));
        int b = (int) (start.getBlue() + t * (end.getBlue() - start.getBlue()));
        return Color.fromRGB(r, g, b);
    }

}
