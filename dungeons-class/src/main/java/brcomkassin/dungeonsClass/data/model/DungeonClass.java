package brcomkassin.dungeonsClass.data.model;

import brcomkassin.dungeonsClass.api.DungeonClassAPI;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

    public List<MemberClass> getMembers() {
        List<MemberClass> memberClasses = new ArrayList<>();
        DungeonClass classe = DungeonClassAPI.get().getMemberClassService().getClass(name);

//        for (UUID uuid : members) {
//            memberClasses.add(DungeonClassAPI.get().getMemberClassService().getMemberClass(uuid));
//        }

        return memberClasses;
    }

}
