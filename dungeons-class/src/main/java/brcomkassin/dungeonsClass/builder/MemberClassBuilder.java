package brcomkassin.dungeonsClass.builder;

import brcomkassin.dungeonsClass.data.model.DungeonClass;
import brcomkassin.dungeonsClass.data.model.MemberClass;

import java.util.*;

public class MemberClassBuilder {

    private UUID uuid;
    private DungeonClass classe;
    private int attributePoints = 0;
   // private Map<AttributeType, Attribute> currentAttributes = new EnumMap<>(AttributeType.class);

    public static MemberClassBuilder of(UUID uuid, DungeonClass classe) {
        return new MemberClassBuilder().uuid(uuid).classe(classe);
    }

    private MemberClassBuilder uuid(UUID uuid) {
        this.uuid = uuid;
        return this;
    }

    private MemberClassBuilder classe(DungeonClass classe) {
        this.classe = classe;
        return this;
    }

    public MemberClassBuilder attributePoints(int points) {
        this.attributePoints = points;
        return this;
    }

}

