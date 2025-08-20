package brcomkassin.dungeonsVisualEffectsLib.context.example;

import brcomkassin.dungeonsVisualEffectsLib.api.IModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.api.ModelProvider;
import brcomkassin.dungeonsVisualEffectsLib.info.AnimationInfo;
import brcomkassin.dungeonsVisualEffectsLib.vfx.VisualEffectScheduler;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class ContextExample implements Listener {

        private final IModelProvider modelProvider = ModelProvider.BETTER_MODELS.getProvider();

    @EventHandler
    public void onPlayer(EntityDamageByEntityEvent event) {
        Entity damage = event.getDamager();

        if (damage instanceof Player player) {

            Entity entity = event.getEntity();

            VisualEffectScheduler.schedule(0)
                    .then(ctx -> modelProvider.playAnimation(JavaPlugin.getProvidingPlugin(null),
                            entity.getLocation().add(0, 1, 0),
                            AnimationInfo.builder()
                                    .modelId("thunder_slash_3")
                                    .animationId("skill")
                                    .looping(false)
                                    .removeAfterTicks(20)
                                    .scale(0.5)
                                    .build())
                    )
                    .thenAfter(0, ctx -> modelProvider.playAnimation(JavaPlugin.getProvidingPlugin(null),
                            entity.getLocation().add(0, 1, 0),
                            AnimationInfo.builder()
                                    .modelId("thunder_slash_3")
                                    .animationId("skill")
                                    .looping(false)
                                    .removeAfterTicks(20)
                                    .scale(0.5)
                                    .build())
                    )
                    .run(entity.getLocation());
        }
    }

}
