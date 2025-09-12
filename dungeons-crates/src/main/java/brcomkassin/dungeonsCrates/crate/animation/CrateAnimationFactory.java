package brcomkassin.dungeonsCrates.crate.animation;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsCrates.crate.animation.types.AscendSpinAnimation;
import brcomkassin.dungeonsCrates.crate.animation.types.BurstAnimation;
import brcomkassin.dungeonsCrates.crate.animation.types.CircleParticleAnimation;
import brcomkassin.dungeonsCrates.crate.animation.types.InterpolatePlayerToEntityAnimation;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.Map;

public class CrateAnimationFactory {

    private final Map<String, CrateAnimation> animations = new HashMap<>();

    public CrateAnimationFactory() {
        animations.put("INTERPOLATION", new InterpolatePlayerToEntityAnimation());
        animations.put("CIRCLE", new CircleParticleAnimation());
        animations.put("SPIN", new AscendSpinAnimation());
        animations.put("BURST", new BurstAnimation());
    }

    public AnimationSequence loadAnimations(ConfigurationSection section) {
        AnimationSequence sequence = new AnimationSequence();

        for (Map<?, ?> animConfig : section.getMapList("animations")) {
            String type = animConfig.get("type").toString().toUpperCase();
            CrateAnimation animation = animations.get(type);

            if (animation == null) {
                KColoredLogger.error("Tipo de animação: " + type + " não encontrada.");
                continue;
            }

            CrateAnimation newInstance = animation.create((Map<String, Object>) animConfig);

            sequence.add(newInstance);
        }
        return sequence;
    }

}
