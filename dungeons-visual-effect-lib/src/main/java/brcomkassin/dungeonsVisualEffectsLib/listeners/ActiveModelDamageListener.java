package brcomkassin.dungeonsVisualEffectsLib.listeners;

import brcomkassin.dungeonsVisualEffectsLib.modelengine.cache.ModelEngineEntityCache;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class ActiveModelDamageListener implements Listener {

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (ModelEngineEntityCache.isImmune(event.getEntity().getUniqueId())) {
            event.setCancelled(true);
        }
    }

}
