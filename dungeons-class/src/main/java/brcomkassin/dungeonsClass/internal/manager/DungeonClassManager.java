package brcomkassin.dungeonsClass.internal.manager;

import brcomkassin.dungeonsClass.data.cache.DungeonClassInMemory;
import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.data.model.MemberClass;

import java.util.Set;
import java.util.UUID;

public class DungeonClassManager {

    private final DungeonClassInMemory memory;

    public DungeonClassManager(DungeonClassInMemory memory) {
        this.memory = memory;
    }

    public void saveClass(DungeonClass dungeonClass) {
        memory.saveClass(dungeonClass);
    }

    public void registerMemberInClass(DungeonClass dungeonClass, MemberClass userClass) {
        memory.cacheAndRegisterMember(dungeonClass, userClass);
    }

    public void unregisterMemberInClass(UUID uuid) {
        memory.unregisterMemberClass(uuid);
    }

    public DungeonClass getClass(String name) {
        return memory.getClass(name);
    }

    public boolean containsClass(String name) {
        return memory.containsClass(name);
    }

    public Set<DungeonClass> getAllClasses() {
        return memory.getAllClasses();
    }

    public boolean hasMemberClass(UUID uuid) {
        return memory.hasMemberClass(uuid);
    }

    public MemberClass getMemberClass(UUID uuid) {
        return memory.getMemberClass(uuid);
    }

}