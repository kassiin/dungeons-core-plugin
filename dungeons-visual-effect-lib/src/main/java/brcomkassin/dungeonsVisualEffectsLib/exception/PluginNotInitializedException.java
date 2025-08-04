package brcomkassin.dungeonsVisualEffectsLib.exception;

public class PluginNotInitializedException extends IllegalStateException {
    public PluginNotInitializedException() {
        super("O plugin ainda não foi inicializado. Certifique-se de chamar VisualEffectScheduler.init(JavaPlugin) no onEnable().");
    }
}

