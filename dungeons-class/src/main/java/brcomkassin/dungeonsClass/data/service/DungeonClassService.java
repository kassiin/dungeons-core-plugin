package brcomkassin.dungeonsClass.data.service;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsClass.data.cache.DungeonClassInMemory;
import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.data.model.MemberClass;
import brcomkassin.dungeonsClass.data.repository.MemberClassRepository;

import java.util.List;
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

    private Optional<MemberClass> findById(UUID uuid) {
        MemberClass cached = dungeonClassInMemory.getMemberClass(uuid);

        if (cached != null) {
            KColoredLogger.info("&aMembro %s encontrado no cache".formatted(uuid));
            return Optional.of(cached);
        }

        Optional<MemberClass> fromDb = memberClassRepository.find(uuid.toString());
        fromDb.ifPresent(memberClass -> dungeonClassInMemory.cacheAndRegisterMember(memberClass.getDungeonClass(), memberClass));
        return fromDb;
    }

    public List<MemberClass> getMembers(DungeonClass dungeonClass) {
        String className = dungeonClass.getName();

        List<MemberClass> cached = dungeonClassInMemory.getMembers(className);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        List<MemberClass> fromDb = memberClassRepository.findByClasse(className);
        dungeonClassInMemory.cacheMembersForClass(className, fromDb);
        return fromDb;
    }

    public Optional<MemberClass> createMemberClass(UUID uuid) {
        return findById(uuid);
    }

    public void save(MemberClass memberClass) {
        memberClassRepository.merge(memberClass);
    }

    public void registerMemberInClass(MemberClass memberClass) {
        if (playerContainsClass(memberClass.getId())) return;
        memberClassRepository.merge(memberClass);
        dungeonClassInMemory.cacheMemberClass(memberClass);
    }

    public void unregisterMemberInClass(MemberClass memberClass) {
        memberClassRepository.remove(memberClass);
        dungeonClassInMemory.unregisterMemberClass(memberClass.getId());
    }

    public boolean playerContainsClass(UUID uuid) {
        return findById(uuid).isPresent();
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

}
