package brcomkassin.dungeonsForge.forge.animation;

import brcomkassin.commons.utils.ComponentUtility;
import brcomkassin.commons.utils.KMessage;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import brcomkassin.dungeonsForge.DungeonsForgeModule;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ForgeCraftEffect {

    private final Plugin plugin;
    private final TranslatorAPI translator = DungeonsForgeModule.getTranslator();

    public ForgeCraftEffect(Plugin plugin) {
        this.plugin = plugin;
    }

    public void playCraftEffect(Player player,
                                List<ItemDisplay> weaponDisplays,
                                Location center,
                                Weapon weapon,
                                WeaponParticleMetadata particleMetadata,
                                List<Consumer<Location>> onDisplayRemove) {

        ItemStack result = weapon.getWeaponItem().clone();

        Particle.DustOptions dustOptions = new Particle.DustOptions(Color.fromRGB(125, 66, 204), 1);
        Location end = center.clone().add(0, 0.2, 0);

        for (ItemDisplay display : weaponDisplays) {
            new BukkitRunnable() {
                double t = 0;
                final double step = 0.08;
                final List<Location> linePoints = new ArrayList<>();
                BukkitRunnable displayRunnable;

                @Override
                public void run() {
                    if (t >= 1) {
                        displayRunnable = new BukkitRunnable() {
                            @Override
                            public void run() {
                                for (double angle = 0; angle < 360; angle += 36) {
                                    double radians = Math.toRadians(angle);
                                    double x = Math.cos(radians) * 0.5;
                                    double z = Math.sin(radians) * 0.5;

                                    Location location = new Location(end.getWorld(),
                                            end.getX() + x,
                                            end.getY() + 0.3,
                                            end.getZ() + z);

                                    end.getWorld().spawnParticle(Particle.DUST, location, 1, dustOptions);
                                }

                                for (Location loc : linePoints) {
                                    loc.getWorld().spawnParticle(Particle.DUST, loc, 1, dustOptions);
                                }
                            }
                        };
                        displayRunnable.runTaskTimer(plugin, 0L, 4L);
                        cancel();
                        Bukkit.getScheduler().runTaskLater(plugin, () -> displayRunnable.cancel(), 120L);
                        return;
                    }

                    Location currentLocation = display.getLocation();

                    double x = lerp(currentLocation.getX(), end.getX(), t);
                    double y = lerp(currentLocation.getY(), end.getY(), t);
                    double z = lerp(currentLocation.getZ(), end.getZ(), t);

                    Location point = new Location(currentLocation.getWorld(), x, y + 0.3, z);
                    linePoints.add(point);
                    currentLocation.getWorld().spawnParticle(Particle.DUST, point, 1, dustOptions);

                    t += step;
                }
            }.runTaskTimer(plugin, 0L, 1L);
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                ItemDisplay display = center.getWorld().spawn(center.clone().add(0, 0.3, 0), ItemDisplay.class, d -> {
                    d.setItemStack(result);
                    d.setGlowing(false);
                    d.setGlowColorOverride(particleMetadata.getColor());
                    d.setBrightness(new Display.Brightness(10, 10));

                    d.setTransformation(new Transformation(
                            new Vector3f(0, 0, 0), new Quaternionf(),
                            new Vector3f(1f, 1f, 1f), new Quaternionf()
                    ));
                });

                Transformation transformation = display.getTransformation();

                new BukkitRunnable() {
                    int ticks = 0;

                    @Override
                    public void run() {
                        if (ticks >= 100 || display.isDead()) {
                            this.cancel();
                            return;
                        }
                        transformation.getRightRotation().rotateY((float) Math.toRadians(3));
                        display.setTransformation(transformation);
                        display.teleport(display.getLocation().add(0, 0.02, 0));

                        ticks++;
                    }
                }.runTaskTimer(plugin, 0, 1);

                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    display.remove();
                    player.getInventory().addItem(result);
                    player.playSound(center, Sound.ENTITY_PLAYER_LEVELUP, 3f, 1.2f);
                    onDisplayRemove.forEach(consumer -> consumer.accept(center));

                    Component component = ComponentUtility.formatName(
                            translator.getMessage(player, "forge-messages.craft-success-prefix")
                    );

                    Component finalSuccessMessage = component
                            .append(weapon.getDisplayName());

                    KMessage.Chat.send(player, finalSuccessMessage);
                }, 90L);
            }
        }.runTaskLater(plugin, 50L);
    }

    private double lerp(double start, double end, double t) {
        return start + (end - start) * t;
    }
}