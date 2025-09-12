package brcomkassin.dungeonsClass.internal;

import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.data.repository.IClassRepository;
import brcomkassin.dungeonsClass.service.DungeonClassService;
import lombok.Getter;

import java.util.HashSet;
import java.util.Set;

@Getter
public class DungeonClassProvider {

    private final Set<DungeonClass> registeredClasses = new HashSet<>();
    private final DungeonClassService dungeonClassService;

    public DungeonClassProvider(IClassRepository memberRepository) {
        this.dungeonClassService = new DungeonClassService(memberRepository, registeredClasses);
    }

}
