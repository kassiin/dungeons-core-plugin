package brcomkassin.dungeonsClass.service;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.data.model.MemberClass;
import brcomkassin.dungeonsClass.data.repository.IClassRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class DungeonClassService {

    private final IClassRepository memberClassRepository;
    private final Set<DungeonClass> registeredClasses;

    public DungeonClassService(IClassRepository memberClassRepository, Set<DungeonClass> registeredClasses) {
        this.memberClassRepository = memberClassRepository;
        this.registeredClasses = registeredClasses;
    }

    public Optional<MemberClass> getMemberClass(UUID uuid) {
        return memberClassRepository.find(uuid);
    }

    public List<MemberClass> getMembers(DungeonClass dungeonClass) {
        return memberClassRepository.findAllByClass(dungeonClass.getName());
    }

    public void registerMemberInClass(MemberClass memberClass) {
        if (memberClassRepository.find(memberClass.getId()).isPresent()) {
            KColoredLogger.info("&eMembro %s já possui uma classe registrada.".formatted(memberClass.getId()));
            return;
        }
        memberClassRepository.save(memberClass);
    }

    public void unregisterMemberInClass(MemberClass memberClass) {
        memberClassRepository.delete(memberClass);
    }

    public void save(MemberClass memberClass) {
        memberClassRepository.save(memberClass);
    }

    public boolean playerContainsClass(UUID uuid) {
        return memberClassRepository.find(uuid).isPresent();
    }

    public DungeonClass getClass(String name) {
        return registeredClasses.stream()
                .filter(dc -> dc.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public Set<DungeonClass> getAllClasses() {
        return registeredClasses;
    }

}
