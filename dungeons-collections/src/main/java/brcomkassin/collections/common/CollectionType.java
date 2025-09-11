package brcomkassin.collections.common;

import org.bukkit.Material;

public enum CollectionType {

    MINING("Mineração", Material.DIAMOND_PICKAXE),
    FISHING("Pesca", Material.FISHING_ROD),
    COMBAT("Combate", Material.DIAMOND_SWORD),
    FORAGING("Lenhador", Material.OAK_SAPLING),
    FARMING("Agricultura", Material.DIAMOND_HOE);

    private final String displayName;
    private final Material icon;

    CollectionType(String displayName, Material icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getIcon() {
        return icon;
    }

    public static CollectionType of(String name) {
        if (name == null) {
            throw new IllegalArgumentException("O nome não pode ser nulo.");
        }
        return CollectionType.valueOf(name.trim().toUpperCase());
    }
}