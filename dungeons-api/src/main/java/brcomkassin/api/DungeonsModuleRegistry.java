package brcomkassin.api;

import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.CopyOnWriteArrayList;

public class DungeonsModuleRegistry {

    private static final List<DungeonsModule> MODULES = new CopyOnWriteArrayList<>();

    public static void register(DungeonsModule module) {
        MODULES.add(module);
        module.enable();
    }

    public static void unregister(DungeonsModule module) {
        MODULES.remove(module);
        module.disable();
    }

    public static void disableAll() {
        ListIterator<DungeonsModule> it = MODULES.listIterator(MODULES.size());
        while (it.hasPrevious()) {
            it.previous().disable();
        }
    }

}
