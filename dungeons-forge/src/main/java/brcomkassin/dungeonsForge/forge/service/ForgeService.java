package brcomkassin.dungeonsForge.forge.service;

import brcomkassin.commons.utils.registry.GenericRegistry;
import brcomkassin.dungeonsForge.forge.Forge;
import lombok.Data;

import java.util.Optional;

@Data
public class ForgeService {

    private final GenericRegistry<String, Forge> forgeRegistry;

    public Optional<Forge> createForge(Forge forge) {
        if (forge == null) return Optional.empty();
        forgeRegistry.register(forge.getName(), forge);
        return Optional.of(forge);
    }

    public Optional<Forge> getForge(String name) {
        return Optional.ofNullable(forgeRegistry.get(name));
    }

    public void removeForge(String name) {
        forgeRegistry.unregister(name);
    }

}
