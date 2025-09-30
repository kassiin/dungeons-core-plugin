package brcomkassin.dungeonsForge.forge.recipe;

import brcomkassin.commons.utils.Config;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsForge.DungeonsForgeModule;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ForgeRecipeConfiguration {

    private static final Pattern DIGITS = Pattern.compile("(\\d+)");
    private final Config config = new Config(DungeonsForgeModule.getPlugin(), "forge/recipes.yml");
    private final ForgeRecipeRegistry registry = new ForgeRecipeRegistry();

    public ForgeRecipeRegistry loadFromConfig() {
        ConfigurationSection root = config.getConfigurationSection("recipes");
        if (root == null) return registry;

        for (String recipeId : root.getKeys(false)) {
            ConfigurationSection rs = root.getConfigurationSection(recipeId);
            if (rs == null) continue;

            String result = rs.getString("result");
            if (result == null) continue;

            List<String> inputs = parseInputs(rs.get("inputs"));
            if (inputs.isEmpty()) continue;

            boolean ordered = rs.isConfigurationSection("inputs");
            ForgeWeaponRecipe recipe = ordered
                    ? ForgeWeaponRecipe.ordered(recipeId, inputs, result)
                    : ForgeWeaponRecipe.unordered(recipeId, inputs, result);

            registry.register(recipe);

            KColoredLogger.info("Receita: " + recipeId + " carregada com sucesso!");
            KColoredLogger.info("Informações da receita: " + recipe);
        }

        return registry;
    }

    public void reload() {
        registry.clear();
        config.reloadDefaultConfig();
        loadFromConfig();
    }

    private List<String> parseInputs(Object raw) {
        if (raw instanceof List<?>) {
            return ((List<?>) raw).stream()
                    .map(Object::toString)
                    .toList();
        }
        if (raw instanceof ConfigurationSection section) {
            TreeMap<Integer, String> ordered = new TreeMap<>();
            for (String key : section.getKeys(false)) {
                String val = section.getString(key);
                if (val == null) continue;

                int idx = parseIndex(key);
                if (idx > 0) ordered.put(idx, val);
            }
            return new ArrayList<>(ordered.values());
        }
        return Collections.emptyList();
    }

    private int parseIndex(String key) {
        Matcher m = DIGITS.matcher(key);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        try {
            return Integer.parseInt(key);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

}
