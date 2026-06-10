package repositories;

import java.util.*;

public abstract class InMemoryRepository<T> {

    protected Map<Integer, T> store =
            new HashMap<>();

    public List<T> findAll() {

        return new ArrayList<>(
                store.values());
    }

    public void deleteById(Integer id) {

        store.remove(id);
    }

    public Optional<T> findById(
            Integer id) {

        return Optional.ofNullable(
                store.get(id));
    }
}