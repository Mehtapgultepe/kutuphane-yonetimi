package library.repository.inmemory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import library.model.Identifiable;
import library.repository.Repository;
import library.util.Require;

/** Verileri bellekte (Map) tutan ortak repository gerçekleştirimi. */
public class InMemoryRepository<T extends Identifiable> implements Repository<T> {

    private final Map<String, T> store = new LinkedHashMap<>();

    @Override
    public void save(T entity) {
        Require.nonNull(entity, "Kaydedilecek nesne");
        store.put(entity.getId(), entity);
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public boolean existsById(String id) {
        return store.containsKey(id);
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(new ArrayList<>(store.values()));
    }
}
