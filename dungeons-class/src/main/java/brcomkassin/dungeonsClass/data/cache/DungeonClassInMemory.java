package brcomkassin.dungeonsClass.data.cache;

import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.data.model.MemberClass;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class DungeonClassInMemory {

    private final Map<UUID, MemberClass> memberClassById = new ConcurrentHashMap<>();
    private final Set<DungeonClass> registeredClasses = ConcurrentHashMap.newKeySet();
    private final Cache<String, List<MemberClass>> membersByClassName = Caffeine.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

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

        membersByClassName.asMap().compute(memberClass.getClasse(), (key, list) -> {
            if (list == null) list = Collections.synchronizedList(new ArrayList<>());
            if (list.stream().noneMatch(m -> m.getId().equals(memberClass.getId()))) {
                list.add(memberClass);
            }
            return list;
        });
    }

    public List<MemberClass> getMembers(String className) {
        List<MemberClass> members = membersByClassName.getIfPresent(className);
        return members != null ? members : Collections.emptyList();
    }


    public void cacheMembersForClass(String className, List<MemberClass> members) {
        membersByClassName.asMap().compute(className, (key, existing) -> {
            if (existing == null) existing = Collections.synchronizedList(new ArrayList<>());
            existing.clear();
            existing.addAll(members);
            for (MemberClass member : members) {
                memberClassById.put(member.getId(), member);
            }
            return existing;
        });
    }

    public void unregisterMemberClass(UUID uuid) {
        MemberClass removed = memberClassById.remove(uuid);
        if (removed != null) {
            List<MemberClass> list = membersByClassName.getIfPresent(removed.getClasse());
            if (list != null) {
                list.removeIf(m -> m.getId().equals(uuid));
            }
        }
    }

    public void clearMembersCacheForClass(String className) {
        List<MemberClass> removed = membersByClassName.asMap().remove(className);
        if (removed != null) {
            for (MemberClass member : removed) {
                memberClassById.remove(member.getId());
            }
        }
    }

}
