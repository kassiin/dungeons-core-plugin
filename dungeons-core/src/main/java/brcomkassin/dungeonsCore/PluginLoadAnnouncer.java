package brcomkassin.dungeonsCore;


import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KGradient;
import java.util.Iterator;
import java.util.Map;

public final class PluginLoadAnnouncer {

    public static void announce(Map<String, KGradient.Palette> messages) {
        Iterator<Map.Entry<String, KGradient.Palette>> iterator = messages.entrySet().iterator();

        if (!iterator.hasNext()) return;

        Map.Entry<String, KGradient.Palette> entry = iterator.next();
        String msg = entry.getKey();
        KGradient.Palette palette = entry.getValue();

        KColoredLogger.info(KGradient.apply(msg, palette, true));
    }
}


