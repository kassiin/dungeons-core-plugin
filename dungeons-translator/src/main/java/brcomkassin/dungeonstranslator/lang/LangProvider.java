package brcomkassin.dungeonstranslator.lang;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LangProvider {

    private static Map<String, FileConfiguration> configs = new ConcurrentHashMap<>();

    public static FileConfiguration get(String plugin, Lang lang) {
        String path = plugin + ":" + lang;
        return configs.get(path);
    }

    public static void add(String plugin, Lang lang, FileConfiguration config) {
        String path = plugin + ":" + lang;
        configs.put(path, config);
    }

    public static void clearAll() {
        configs.clear();
    }

}
