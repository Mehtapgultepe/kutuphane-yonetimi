package library.repository;

import java.util.List;
import java.util.Optional;

import library.model.Identifiable;

/** Repository kalıbı: verinin nerede saklandığını iş mantığından gizler. */
public interface Repository<T extends Identifiable> {

    void save(T entity);

    Optional<T> findById(String id);

    boolean existsById(String id);

    List<T> findAll();
}
