package brcomkassin.dungeonsVisualEffectsLib.api;

import brcomkassin.dungeonsVisualEffectsLib.bettermodel.BetterModelFacade;
import brcomkassin.dungeonsVisualEffectsLib.modelengine.ModelEngineFacade;
import lombok.Getter;

@Getter
public enum ModelProvider {
    MODEL_ENGINE(new ModelEngineFacade()),
    BETTER_MODELS(new BetterModelFacade());

    private final IModelProvider provider;

    ModelProvider(IModelProvider provider) {
        this.provider = provider;
    }

}