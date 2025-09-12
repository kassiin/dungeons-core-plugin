package brcomkassin.dungeonsCrates.crate;

import brcomkassin.dungeonsCrates.crate.animation.AnimationSequence;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Builder
public class CrateVisual {
    private final String modelId;
    private final String animationId;
    private final String particleColor;
    private final AnimationSequence animationSequence;
}
