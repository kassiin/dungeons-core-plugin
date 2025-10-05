package brcomkassin.dungeonsForge.forge.repository;

import brcomkassin.commons.utils.registry.GenericOptionalRegistry;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class CachedForgeInteractionRepository extends GenericOptionalRegistry<String, String> {
}
