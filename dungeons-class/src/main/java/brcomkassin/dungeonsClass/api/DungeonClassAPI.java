package brcomkassin.dungeonsClass.api;

import brcomkassin.dungeonsClass.internal.DungeonClassProvider;
import brcomkassin.dungeonsClass.service.DungeonClassService;
import lombok.Getter;

@Getter
public class DungeonClassAPI {

    private final DungeonClassProvider provider;
    private static DungeonClassAPI INSTANCE;

    private DungeonClassAPI(DungeonClassProvider provider) {
        this.provider = provider;
    }

    public static void create(DungeonClassProvider provider) {
        if (INSTANCE == null) {
            INSTANCE = new DungeonClassAPI(provider);
        }
    }

    public static DungeonClassAPI get() {
        return INSTANCE;
    }

    public DungeonClassService getMemberClassService() {
        return provider.getDungeonClassService();
    }

}