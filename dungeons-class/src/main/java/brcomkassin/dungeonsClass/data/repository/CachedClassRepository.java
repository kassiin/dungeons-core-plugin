package brcomkassin.dungeonsClass.data.repository;

import brcomkassin.dungeonsClass.data.model.MemberClass;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class CachedClassRepository implements IClassRepository {

    private final IClassRepository delegate;
    private final Cache<UUID, MemberClass> memberCache;
    private final Cache<String, List<MemberClass>> membersByClassCache;

    public CachedClassRepository(IClassRepository delegate) {
        this.delegate = delegate;

        this.memberCache = Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .build();

        this.membersByClassCache = Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .build();
    }

    @Override
    public void init() {
        delegate.init();
    }

    @Override
    public void save(MemberClass memberClass) {
        delegate.save(memberClass);
        memberCache.put(memberClass.getId(), memberClass);

        membersByClassCache.asMap().compute(memberClass.getClasse(), (k, v) -> {
            if (v == null) v = new ArrayList<>();
            v.removeIf(m -> m.getId().equals(memberClass.getId()));
            v.add(memberClass);
            return v;
        });
    }

    @Override
    public Optional<MemberClass> find(UUID id) {
        return Optional.ofNullable(
                memberCache.get(id, k -> delegate.find(k).orElse(null))
        );
    }

    @Override
    public void delete(MemberClass memberClass) {
        delegate.delete(memberClass);
        memberCache.invalidate(memberClass.getId());

        List<MemberClass> list = membersByClassCache.getIfPresent(memberClass.getClasse());
        if (list != null) {
            list.removeIf(m -> m.getId().equals(memberClass.getId()));
        }
    }

    @Override
    public List<MemberClass> findAllByClass(String className) {
        return membersByClassCache.get(className, delegate::findAllByClass);
    }

}
