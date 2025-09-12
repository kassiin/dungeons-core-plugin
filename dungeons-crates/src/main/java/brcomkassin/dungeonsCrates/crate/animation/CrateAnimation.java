package brcomkassin.dungeonsCrates.crate.animation;

import brcomkassin.dungeonsCrates.crate.rewards.CrateRewardChance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.Map;

public interface CrateAnimation {
    void play(Entity crateEntity, Player player, CrateRewardChance rewardChance, Runnable onFinish);

    long getRewardDelay();

    long getRemoveDelay();

    boolean isShouldGiveReward();

    boolean isShouldRemoveEntity();

    long getNextDelay();

    CrateAnimation create(Map<String, Object> config);

}
