package brcomkassin.dungeonsVisualEffectsLib.vfx;

import brcomkassin.dungeonsVisualEffectsLib.context.EffectContext;
import brcomkassin.dungeonsVisualEffectsLib.exception.PluginNotInitializedException;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Consumer;

public class VisualEffectScheduler {

    private static JavaPlugin plugin;

    private final Queue<ScheduledTask> tasks = new ConcurrentLinkedDeque<>();
    private final EffectContext context = new EffectContext();

    public static void init(JavaPlugin mainPlugin) {
        plugin = mainPlugin;
    }

    public static VisualEffectScheduler schedule(long delay) {
        delay = Math.max(1, delay);
        VisualEffectScheduler scheduler = new VisualEffectScheduler();
        scheduler.thenAfter(delay, ctx -> {
        });
        return scheduler;
    }

    public VisualEffectScheduler then(Consumer<EffectContext> task) {
        return thenAfter(1, task);
    }

    public VisualEffectScheduler thenAfter(long delay, Consumer<EffectContext> task) {
        tasks.add(new ScheduledTask(delay, task));
        return this;
    }

    public void run(Location anchor) {
        runNext(anchor);
    }

    private void runNext(Location anchor) {
        ScheduledTask task = tasks.poll();
        if (task == null) return;

        if (plugin == null) throw new PluginNotInitializedException();

        Bukkit.getRegionScheduler().runDelayed(plugin, anchor, scheduledTask -> {
            task.task.accept(context);
            runNext(anchor);
        }, Math.max(1, task.delay));
    }

    private record ScheduledTask(long delay, Consumer<EffectContext> task) {
    }

}



