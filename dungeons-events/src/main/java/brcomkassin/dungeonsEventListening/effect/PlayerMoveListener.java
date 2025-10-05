package brcomkassin.dungeonsEventListening.effect;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerMoveListener implements Listener {

    private final Color startColor = Color.fromRGB(255, 0, 212);
    private final Color endColor   = Color.fromRGB(0, 249, 255);

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        for (int theta = 0; theta < 360; theta += 1) {
            double thetaRadians = Math.toRadians(theta);

            double radius = 3 * Math.sin(6 - Math.cos(8 * thetaRadians));
            double xFinal = radius * Math.cos(thetaRadians);
            double zFinal = radius * Math.sin(thetaRadians);

            Location particleLoc = player.getLocation().clone().add(xFinal, 1.5, zFinal);

            float t = theta / 360f;

            int r = (int) (startColor.getRed()   + t * (endColor.getRed()   - startColor.getRed()));
            int g = (int) (startColor.getGreen() + t * (endColor.getGreen() - startColor.getGreen()));
            int b = (int) (startColor.getBlue()  + t * (endColor.getBlue()  - startColor.getBlue()));

            Particle.DustOptions dust = new Particle.DustOptions(Color.fromRGB(r, g, b), 1f);

            player.getWorld().spawnParticle(
                    Particle.DUST,
                    particleLoc,
                    1,
                    dust
            );
        }
    }
}