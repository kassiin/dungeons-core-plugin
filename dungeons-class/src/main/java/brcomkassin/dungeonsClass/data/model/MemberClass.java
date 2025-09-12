package brcomkassin.dungeonsClass.data.model;

import brcomkassin.dungeonsClass.api.DungeonClassAPI;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
public class MemberClass {

    private String classe;
    private int attributePoints = 0;
    private final UUID id;

    public MemberClass(UUID uuid, String classe) {
        this.id = uuid;
        this.classe = classe;
    }

    public void setDungeonClass(DungeonClass dungeonClass) {
        this.classe = dungeonClass.getName();
    }

    public DungeonClass getDungeonClass() {
        return DungeonClassAPI.get().getProvider().getDungeonClassService().getClass(classe);
    }

    public void addAttributePoints(int amount) {
        this.attributePoints += amount;
    }

    public void useAttributePoints(int amount) {
        if (attributePoints >= amount) {
            this.attributePoints -= amount;
        }
    }

    public String toJsonDebug() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(this);
    }

    @Override
    public String toString() {
        return "MemberClass{" +
                "classe='" + classe + '\'' +
                ", attributePoints=" + attributePoints +
                '}';
    }
}

