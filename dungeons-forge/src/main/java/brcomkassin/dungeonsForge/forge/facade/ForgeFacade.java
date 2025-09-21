package brcomkassin.dungeonsForge.forge.facade;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsForge.forge.Forge;
import brcomkassin.dungeonsForge.forge.ForgeConfiguration;
import brcomkassin.dungeonsForge.forge.recipe.ForgeRecipeConfiguration;
import brcomkassin.dungeonsForge.forge.service.ForgeService;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collection;
import java.util.Optional;

@Getter
public class ForgeFacade {

    private final ForgeService service;
    private final ForgeConfiguration forgeConfiguration;
    private final ForgeRecipeConfiguration forgeRecipeConfiguration;

    public ForgeFacade(ForgeService service, ForgeConfiguration forgeConfiguration, ForgeRecipeConfiguration forgeRecipeConfiguration) {
        this.service = service;
        this.forgeConfiguration = forgeConfiguration;
        this.forgeRecipeConfiguration = forgeRecipeConfiguration;
    }

    public void createForge(Forge forge) {
        service.createForge(forge);
        forgeConfiguration.saveForge(forge);
    }

    public void removeForge(Forge forge) {
        service.removeForge(forge);
        forgeConfiguration.saveAll(service.getAllForges());
    }

    public void addReferencePoint(Forge forge, Location point) {
        boolean addReferencePoint = service.addReferencePoint(forge, point);
        if (!addReferencePoint) return;
        forgeConfiguration.saveForge(forge);
    }

    public void removeReferencePoint(Forge forge, int index) {
        service.removeReferencePoint(forge, index);
        forgeConfiguration.saveForge(forge);
    }

    public void removeReferencePoint(Forge forge, Location location) {

    //   KColoredLogger.info("Removendo ponto de referência da forja " + forge.getName() + " na yml.");
    //   forge.getPoints().forEach((idx, l) -> {
    //       KColoredLogger.info("Pontos: " + idx + " [location]: " + l);
    //   });
        service.removeReferencePoint(forge, location);
        forgeConfiguration.saveForge(forge);

   //  forge.getPoints().forEach((idx, l) -> {
   //      KColoredLogger.info("Pontos após remoção: " + idx + " [location]: " + l);
   //  });
    }

    public Optional<Forge> getForgeByName(String name) {
        return service.getForgeByName(name);
    }

    public Collection<Forge> getAllForges() {
        return service.getAllForges();
    }

    public void init() {
        forgeConfiguration.load().forEach((id, forge) -> service.createForge(forge));
    }

    public void shutdown() {
        forgeConfiguration.saveAll(service.getAllForges());
    }
}

