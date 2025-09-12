package brcomkassin.dungeonsCrates.crate.rewards.creator;

import brcomkassin.dungeonsCrates.crate.rarity.RewardRarity;
import brcomkassin.dungeonsCrates.crate.rewards.Reward;
import org.bukkit.configuration.ConfigurationSection;

public interface IRewardCreator {
    Reward create(String id, RewardRarity rarity, ConfigurationSection section);
}