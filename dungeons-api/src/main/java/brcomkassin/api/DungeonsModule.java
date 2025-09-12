package brcomkassin.api;

public interface DungeonsModule {
    void enable();
    default void disable() {
    }
}

