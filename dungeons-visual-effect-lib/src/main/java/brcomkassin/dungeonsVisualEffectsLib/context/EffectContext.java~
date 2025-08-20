package brcomkassin.dungeonsVisualEffectsLib.context;


import brcomkassin.commons.utils.KColoredLogger;
import com.ticxo.modelengine.api.model.ModeledEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class EffectContext {
    private final Map<String, ModeledEntity> data = new HashMap<>();

    public <T> void set(String key, ModeledEntity value) {
        data.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        return (T) data.get(key);
    }

    public boolean has(String key) {
        return data.containsKey(key);
    }

    public void clear() {
        var snapshot = new ArrayList<>(data.values());
        data.clear();
        for (ModeledEntity entity : snapshot) {
            try {
                if (entity.isDestroyed()) continue;
                entity.destroy();
            } catch (Exception e) {
                KColoredLogger.error("Erro ao destruir ModeledEntity no contexto: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
