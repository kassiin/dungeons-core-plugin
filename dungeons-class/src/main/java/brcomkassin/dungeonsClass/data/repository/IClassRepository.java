package brcomkassin.dungeonsClass.data.repository;

import brcomkassin.dungeonsClass.data.model.MemberClass;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IClassRepository {

    void init();
    void save(MemberClass memberClass);
    Optional<MemberClass> find(UUID id);
    void delete(MemberClass memberClass);
    List<MemberClass> findAllByClass(String className);
}