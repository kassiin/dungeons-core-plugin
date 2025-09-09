package brcomkassin.collections.common;

public enum CollectionType {

    MINING,
    FISHING,
    COMBAT,
    FORAGING,
    FARMING;

    public static CollectionType of(String name) {
        final String upper = name.toUpperCase();
        return CollectionType.valueOf(upper);
    }
}
