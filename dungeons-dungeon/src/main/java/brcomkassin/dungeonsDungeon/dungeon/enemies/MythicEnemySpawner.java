package brcomkassin.dungeonsDungeon.dungeon.enemies;

import brcomkassin.commons.utils.KColoredLogger;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.mobs.ActiveMob;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import java.util.Optional;

public class MythicEnemySpawner implements EnemySpawner {
    private final String mythicId;

    public MythicEnemySpawner(String mythicId) {
        this.mythicId = mythicId;
        KColoredLogger.info(mythicId);
    }

    @Override
    public LivingEntity spawn(Location loc) {
        Optional<MythicMob> mob = MythicBukkit.inst().getMobManager().getMythicMob(mythicId);
        if (mob.isPresent()) {
            ActiveMob am = mob.get().spawn(BukkitAdapter.adapt(loc), 1);
            return (LivingEntity) am.getEntity().getBukkitEntity();
        }
        throw new IllegalStateException("MythicMob not found: " + mythicId);
    }

}