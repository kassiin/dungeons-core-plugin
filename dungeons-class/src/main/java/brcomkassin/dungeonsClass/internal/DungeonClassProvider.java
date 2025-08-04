package brcomkassin.dungeonsClass.internal;

import brcomkassin.dungeonsClass.data.service.DungeonClassService;
import brcomkassin.dungeonsClass.internal.manager.DungeonClassManager;
import brcomkassin.dungeonsClass.data.cache.DungeonClassInMemory;
import lombok.Getter;

@Getter
public class DungeonClassProvider {

    private final DungeonClassInMemory dungeonClassInMemory;
    private final DungeonClassManager dungeonClassManager;
    private final DungeonClassService dungeonClassService;

    public DungeonClassProvider(DungeonClassService dungeonClassService, DungeonClassInMemory dungeonClassInMemory) {
        this.dungeonClassService = dungeonClassService;
        this.dungeonClassInMemory = new DungeonClassInMemory();
        this.dungeonClassManager = new DungeonClassManager(dungeonClassInMemory);
    }

}