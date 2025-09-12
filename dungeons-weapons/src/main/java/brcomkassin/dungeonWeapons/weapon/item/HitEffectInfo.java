package brcomkassin.dungeonWeapons.weapon.item;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HitEffectInfo {
    private String modelId;
    private String animationId;
    private int removeAfterTicks;
    private double speed;
    private double scale;
}