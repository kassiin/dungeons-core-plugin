package brcomkassin.dungeonsCrates.crate.rewards;

import lombok.Data;

@Data
public class CrateRewardChance {
    private final Reward reward;
    private double chance;

    public CrateRewardChance(Reward reward, double chance) {
        this.reward = reward;
        this.chance = chance;
    }

}