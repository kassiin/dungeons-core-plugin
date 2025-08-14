package brcomkassin.dungeonsClass.data.cache;

import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.data.model.MemberClass;

import java.util.*;
import java.util.stream.Collectors;

public class DungeonClassInMemory {

    private final Map<UUID, MemberClass> memberClassById = new HashMap<>();
    private final Set<DungeonClass> registeredClasses = new HashSet<>();
    private final Map<String, List<MemberClass>> membersByClassName = new HashMap<>();

    public void saveClass(DungeonClass dungeonClass) {
        registeredClasses.add(dungeonClass);
    }

    public DungeonClass getClass(String name) {
        return registeredClasses.stream()
                .filter(dungeonClass -> dungeonClass.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public boolean containsClass(String name) {
        return registeredClasses.stream()
                .anyMatch(dungeonClass -> dungeonClass.getName().equalsIgnoreCase(name));
    }

    public Set<DungeonClass> getAllClasses() {
        return registeredClasses;
    }

    public Set<String> getAllClassNames() {
        return registeredClasses.stream()
                .map(DungeonClass::getName)
                .collect(Collectors.toSet());
    }

    public void cacheAndRegisterMember(DungeonClass dungeonClass, MemberClass memberClass) {
        memberClassById.put(memberClass.getId(), memberClass);
        dungeonClass.addMember(memberClass.getId());
    }

    public MemberClass getMemberClass(UUID uuid) {
        return memberClassById.get(uuid);
    }

    public boolean hasMemberClass(UUID uuid) {
        return memberClassById.containsKey(uuid);
    }

    public void cacheMemberClass(MemberClass memberClass) {
        memberClassById.put(memberClass.getId(), memberClass);

        membersByClassName.computeIfAbsent(memberClass.getClasse(), k -> new ArrayList<>());
        List<MemberClass> list = membersByClassName.get(memberClass.getClasse());

        if (list.stream().noneMatch(m -> m.getId().equals(memberClass.getId()))) {
            list.add(memberClass);
        }
    }

    public List<MemberClass> getMembers(String className) {
        return membersByClassName.getOrDefault(className, new ArrayList<>());
    }

    public void cacheMembersForClass(String className, List<MemberClass> members) {
        membersByClassName.put(className, new ArrayList<>(members));
        for (MemberClass member : members) {
            memberClassById.put(member.getId(), member);
        }
    }

    public void unregisterMemberClass(UUID uuid) {
        MemberClass removed = memberClassById.remove(uuid);
        if (removed != null) {
            List<MemberClass> list = membersByClassName.get(removed.getClasse());
            if (list != null) {
                list.removeIf(m -> m.getId().equals(uuid));
            }
        }
    }

    public void clearMembersCacheForClass(String className) {
        List<MemberClass> removed = membersByClassName.remove(className);
        if (removed != null) {
            for (MemberClass member : removed) {
                memberClassById.remove(member.getId());
            }
        }
    }

}
