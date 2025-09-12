package brcomkassin.dungeonsCrates.crate.rewards;

import brcomkassin.commons.utils.KColoredLogger;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RewardChanceService {

    public List<CrateRewardChance> normalizeChances(List<CrateRewardChance> rewards) {
        double totalChance = rewards.stream().mapToDouble(CrateRewardChance::getChance).sum();

        if (totalChance == 100.0) return rewards;

        double difference = 100.0 - totalChance;

        if (Math.abs(difference) < 0.001) return rewards;

        List<CrateRewardChance> sortedRewards = rewards.stream()
                .sorted(Comparator.comparingInt(r -> r.getReward().getRarity().ordinal()))
                .toList();

        for (CrateRewardChance reward : sortedRewards) {
            double newChance = reward.getChance() + difference;
            if (newChance >= 0) {
                reward.setChance(newChance);
                KColoredLogger.info("Chance de " + reward.getReward().getId() + " ajustada para: " + newChance);
                break;
            }
        }
        return rewards;
    }

    public CrateRewardChance getRandomReward(List<CrateRewardChance> rewards) {
        if (rewards.isEmpty()) return null;

        double value = ThreadLocalRandom.current().nextDouble(100);
        double cumulativeChance = 0.0;

        for (CrateRewardChance reward : rewards) {
            cumulativeChance += reward.getChance();
            if (value <= cumulativeChance) return reward;
        }
        return null;
    }

}
