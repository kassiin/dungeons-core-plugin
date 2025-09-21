package brcomkassin.dungeonsForge.forge.provider;

import brcomkassin.commons.utils.registry.GenericOptionalRegistry;
import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsForge.forge.Forge;
import brcomkassin.dungeonsForge.forge.ForgeConfiguration;
import brcomkassin.dungeonsForge.forge.facade.ForgeFacade;
import brcomkassin.dungeonsForge.forge.recipe.ForgeRecipeConfiguration;
import brcomkassin.dungeonsForge.forge.repository.*;
import brcomkassin.dungeonsForge.forge.service.ForgeService;
import lombok.Getter;
import org.bukkit.Location;

import javax.inject.Singleton;
import java.util.UUID;

@Getter
@Singleton
public class ForgeProvider {

    private final ForgeService forgeService;
    private final ForgeFacade forgeFacade;
    private static ForgeProvider instance;

    private ForgeProvider() {
        GenericRegistry<String, Forge> forgeRepository = new CachedForgeRepository();
        GenericRegistry<Location, Forge> forgeLocationRepository = new CachedForgeLocationRepository();
        GenericRegistry<Location, Forge> forgeReferenceRepository = new CachedReferencePointRepository();
        GenericRegistry<Location, UUID> forgeUsingRegistry = new CachedForgePointLockerRepository();
        GenericOptionalRegistry<String, String> forgetInteractionRegistry = new CachedForgeInteractionRepository();

        ForgeConfiguration forgeConfiguration = new ForgeConfiguration();
        ForgeRecipeConfiguration forgeRecipeConfiguration = new ForgeRecipeConfiguration();

        forgeService = new ForgeService(
                forgeRepository,
                forgeLocationRepository,
                forgeReferenceRepository,
                forgeUsingRegistry,
                forgetInteractionRegistry
        );

        forgeFacade = new ForgeFacade(forgeService, forgeConfiguration, forgeRecipeConfiguration);
    }

    public static ForgeProvider getInstance() {
        if (instance == null) {
            instance = new ForgeProvider();
        }
        return instance;
    }
}