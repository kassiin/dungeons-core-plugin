package brcomkassin.commons.utils;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.Optional;

public class KTargetingUtils {
    /**
     * Encontra o melhor alvo potencial para um jogador dentro de um cone de visão.
     *
     * @param player         O jogador que está mirando.
     * @param radius         O raio máximo para procurar por alvos.
     * @param angleThreshold O ângulo máximo do cone em graus (ex: 30 graus).
     * @return Um Optional contendo a melhor entidade alvo, ou vazio se nenhum alvo for encontrado.
     */
    public static Optional<LivingEntity> findBestTargetInCone(Player player, double radius, double angleThreshold) {
        Collection<Entity> nearbyEntities = player.getNearbyEntities(radius, radius, radius);

        LivingEntity bestTarget = null;
        double highestDotProduct = -1.0;

        Vector playerDirection = player.getEyeLocation().getDirection();
        Location playerEyeLocation = player.getEyeLocation();

        double minDotProduct = Math.cos(Math.toRadians(angleThreshold));

        for (Entity entity : nearbyEntities) {
            if (!(entity instanceof LivingEntity target) || target.isDead() || target.equals(player)) {
                continue;
            }

            Vector toTargetVector = target.getEyeLocation().subtract(playerEyeLocation).toVector().normalize();

            double dotProduct = playerDirection.dot(toTargetVector);

            if (dotProduct > minDotProduct && dotProduct > highestDotProduct) {
                if (isObstructed(playerEyeLocation, target.getEyeLocation())) {
                    continue;
                }
                highestDotProduct = dotProduct;
                bestTarget = target;
            }
        }

        return Optional.ofNullable(bestTarget);
    }


    private static boolean isObstructed(Location start, Location end) {
        Vector direction = end.clone().subtract(start).toVector();
        double distance = start.distance(end);
        var rayTraceResult = start.getWorld().rayTraceBlocks(start, direction, distance,
                org.bukkit.FluidCollisionMode.NEVER, true); // O último 'true' ignora passáveis como grama
        return rayTraceResult != null;
    }
}
