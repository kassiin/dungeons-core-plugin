package brcomkassin.dungeonsForge.forge.recipe;

import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

@Getter
public class ForgeWeaponRecipe {
    private final String id;
    private final boolean ordered;
    private final List<String> inputs;
    private final String resultKey;

    public ForgeWeaponRecipe(String id, boolean ordered, List<String> inputs, String resultKey) {
        this.id = Objects.requireNonNull(id);
        this.ordered = ordered;
        this.inputs = List.copyOf(inputs);
        this.resultKey = resultKey;
    }

    public static ForgeWeaponRecipe ordered(String id, List<String> inputs, String resultKey) {
        return new ForgeWeaponRecipe(id, true, inputs, resultKey);
    }

    public static ForgeWeaponRecipe unordered(String id, List<String> inputs, String resultKey) {
        return new ForgeWeaponRecipe(id, false, inputs, resultKey);
    }

    public int getInputCount() { return inputs.size(); }


    public boolean matches(Map<Integer, String> placedSlots) {
        if (ordered) {
            for (int i = 1; i <= inputs.size(); i++) {
                String expected = inputs.get(i - 1);
                String actual = placedSlots.get(i);
                if (actual == null) return false;
                if (!expected.equalsIgnoreCase(actual)) return false;
            }
            return true;
        } else {
            List<String> actual = placedSlots.values().stream()
                    .filter(Objects::nonNull)
                    .map(s -> s.toLowerCase(Locale.ROOT))
                    .collect(Collectors.toList());

            if (actual.size() != inputs.size()) return false;

            List<String> expected = inputs.stream()
                    .map(s -> s.toLowerCase(Locale.ROOT))
                    .collect(Collectors.toList());

            Collections.sort(actual);
            Collections.sort(expected);
            return actual.equals(expected);
        }
    }

    @Override
    public String toString() {
        return "ForgeRecipe{" +
                "id='" + id + '\'' +
                ", ordered=" + ordered +
                ", inputs=" + inputs +
                ", resultKey='" + resultKey + '\'' +
                '}';
    }
}
