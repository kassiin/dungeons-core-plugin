package brcomkassin.dungeonWeapons;

import com.ticxo.modelengine.api.model.ModeledEntity;

import java.util.*;

public class ModelEngineAnimationCache {

    private static final Set<UUID> modelMap = new HashSet<>();

    public static void add(UUID id) {
        modelMap.add(id);
    }

    public static boolean contains(UUID id) {
        return modelMap.contains(id);
    }

    public static void remove(UUID id) {
        modelMap.remove(id);
    }

}
