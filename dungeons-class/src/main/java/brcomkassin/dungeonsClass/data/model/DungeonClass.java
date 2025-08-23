package brcomkassin.dungeonsClass.data.model;

import brcomkassin.dungeonsClass.data.service.DungeonClassService;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
@AllArgsConstructor
public class DungeonClass {

    private final String name;
    private final List<UUID> members = new ArrayList<>();

    public void addMember(UUID uuid) {
        members.add(uuid);
    }

    public void removeMember(UUID uuid) {
        members.remove(uuid);
    }

    public boolean hasMember(UUID uuid) {
        return members.contains(uuid);
    }

    public List<MemberClass> getMembers(DungeonClassService service) {
        DungeonClass dungeonClass = service.getClass(name);
        return service.getMembers(dungeonClass);
    }

}
