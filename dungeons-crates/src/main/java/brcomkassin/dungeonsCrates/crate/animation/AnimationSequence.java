package brcomkassin.dungeonsCrates.crate.animation;

import brcomkassin.dungeonsCrates.DungeonsCratesModule;
import brcomkassin.dungeonsCrates.crate.rewards.CrateRewardChance;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AnimationSequence {
    private final List<CrateAnimation> animations = new ArrayList<>();

    public AnimationSequence add(CrateAnimation animation) {
        animations.add(animation);
        return this;
    }

    public void play(Entity entity, Player player, CrateRewardChance rewardChance) {
        play(entity, player, rewardChance, anim -> {
        });
    }

    public void play(Entity entity, Player player, CrateRewardChance rewardChance, Consumer<CrateAnimation> onEach) {
        playNext(0, entity, player, rewardChance, onEach, () -> {
        });
    }

    private void playNext(int index, Entity entity, Player player, CrateRewardChance rewardChance, Consumer<CrateAnimation> onEach, Runnable onFinish) {
        if (index >= animations.size()) {
            if (onFinish != null) onFinish.run();
            return;
        }

        CrateAnimation current = animations.get(index);

        current.play(entity, player, rewardChance, () -> {
            onEach.accept(current);

            long nextDelay = current.getNextDelay();
            if (nextDelay > 0) {
                Bukkit.getScheduler().runTaskLater(
                        DungeonsCratesModule.getPlugin(),
                        () -> playNext(index + 1, entity, player, rewardChance, onEach, onFinish),
                        nextDelay
                );
            } else {
                playNext(index + 1, entity, player, rewardChance, onEach, onFinish);
            }
        });
    }

    @Override
    public String toString() {
        return animations.toString();
    }

}
