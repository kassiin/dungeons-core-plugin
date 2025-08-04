package brcomkassin.dungeonsVisualEffectsLib.vfx;

import brcomkassin.dungeonsVisualEffectsLib.context.EffectContext;
import brcomkassin.dungeonsVisualEffectsLib.exception.PluginNotInitializedException;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.function.Consumer;

public class VisualEffectScheduler {

    private static JavaPlugin plugin;

    private final Queue<ScheduledTask> tasks = new ArrayDeque<>();
    private final EffectContext context = new EffectContext();

    public static void init(JavaPlugin mainPlugin) {
        plugin = mainPlugin;
    }

    public static VisualEffectScheduler schedule(long delay) {
        VisualEffectScheduler scheduler = new VisualEffectScheduler();
        scheduler.thenAfter(delay, ctx -> {
        });
        return scheduler;
    }

    public VisualEffectScheduler then(Consumer<EffectContext> task) {
        return thenAfter(0, task);
    }

    public VisualEffectScheduler thenAfter(long delay, Consumer<EffectContext> task) {
        tasks.add(new ScheduledTask(delay, task));
        return this;
    }

    public void run() {
        runNext();
    }

    private void runNext() {
        ScheduledTask task = tasks.poll();
        if (task == null) return;

        if (plugin == null) throw new PluginNotInitializedException();

        new BukkitRunnable() {
            @Override
            public void run() {
                task.task.accept(context);
                runNext();
            }
        }.runTaskLater(plugin, task.delay);
    }

    private record ScheduledTask(long delay, Consumer<EffectContext> task) {
    }

}



