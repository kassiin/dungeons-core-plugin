package brcomkassin.dungeonsForge.forge.recipe;

import brcomkassin.dungeonWeapons.weapon.Weapon;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.function.Function;

public class ForgeRecipeRegistry {
    private final Map<String, ForgeWeaponRecipe> recipes = new LinkedHashMap<>();

    public void register(ForgeWeaponRecipe recipe) {
        recipes.put(recipe.getId(), recipe);
    }

    public Optional<ForgeWeaponRecipe> get(String id) {
        return Optional.ofNullable(recipes.get(id));
    }

    public Collection<ForgeWeaponRecipe> getAll() {
        return Collections.unmodifiableCollection(recipes.values());
    }

    public Optional<ForgeWeaponRecipe> findMatch(Map<Integer, String> placedIds) {
        return recipes.values().stream()
                .filter(r -> r.matches(placedIds))
                .findFirst();
    }

    public void clear() {
        recipes.clear();
    }

    public Weapon resolveResult(ForgeWeaponRecipe recipe, Function<String, Weapon> resultResolver) {
        return resultResolver.apply(recipe.getResultKey());
    }

}
