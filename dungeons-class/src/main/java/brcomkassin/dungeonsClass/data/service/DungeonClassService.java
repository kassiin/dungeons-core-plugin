package brcomkassin.dungeonsClass.data.service;

import brcomkassin.dungeonsClass.data.cache.DungeonClassInMemory;
import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.data.model.MemberClass;
import brcomkassin.dungeonsClass.data.repository.MemberClassRepository;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class DungeonClassService {

    private final MemberClassRepository memberClassRepository;
    private final DungeonClassInMemory dungeonClassInMemory;

    public DungeonClassService(MemberClassRepository memberClassRepository, DungeonClassInMemory dungeonClassInMemory) {
        this.memberClassRepository = memberClassRepository;
        this.dungeonClassInMemory = dungeonClassInMemory;
    }

    public void registerMemberInClass(DungeonClass dungeonClass, MemberClass memberClass) {
        if (playerContainsClass(memberClass.getId())) return;

        memberClassRepository.merge(memberClass);
        dungeonClassInMemory.registerMemberClass(dungeonClass, memberClass);
    }

    public void save(MemberClass memberClass) {
        memberClassRepository.merge(memberClass);
    }

    public void unregisterMemberInClass(MemberClass memberClass) {
        memberClassRepository.remove(memberClass);
        dungeonClassInMemory.unregisterMemberClass(memberClass.getId());
    }

    public boolean playerContainsClass(UUID uuid) {
        return findById(uuid).isPresent();
    }

    private Optional<MemberClass> findById(UUID uuid) {
        if (dungeonClassInMemory.getMemberClass(uuid) != null) {
            return Optional.of(dungeonClassInMemory.getMemberClass(uuid));
        }
        Optional<MemberClass> optional = memberClassRepository.find(uuid.toString());
        optional.ifPresent(memberClass -> dungeonClassInMemory.registerMemberClass(memberClass.getDungeonClass(), memberClass));
        return optional;
    }

    public Optional<MemberClass> getMemberClass(UUID uuid) {
        return findById(uuid);
    }

    public DungeonClass getClass(String name) {
        return dungeonClassInMemory.getClass(name);
    }

    public Set<DungeonClass> getAllClasses() {
        return dungeonClassInMemory.getAllClasses();
    }

    public Optional<MemberClass> createMemberClass(UUID uuid) {
        return findById(uuid);
    }

}
