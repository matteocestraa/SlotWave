package it.uniroma2.ispw.slotwave.dao.memory;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public class InMemoryStore<T> {
    private final Map<String, T> rows = new LinkedHashMap<>();
    private final Function<T, String> idOf;

    public InMemoryStore(Function<T, String> idOf) {
        this.idOf = idOf;
    }

    public synchronized Optional<T> findById(String id) {
        return Optional.ofNullable(rows.get(id));
    }

    public synchronized List<T> findWhere(Predicate<T> filter) {
        return rows.values().stream().filter(filter).toList();
    }

    public synchronized <K extends Comparable<K>> List<T> findWhere(Predicate<T> filter, Function<T, K> sortKey) {
        return rows.values().stream().filter(filter).sorted(Comparator.comparing(sortKey)).toList();
    }

    public synchronized void save(T entity) {
        rows.put(idOf.apply(entity), entity);
    }

    protected final synchronized Map<String, T> snapshot() {
        return new LinkedHashMap<>(rows);
    }

    protected final synchronized void loadAll(Map<String, T> loaded) {
        rows.clear();
        rows.putAll(loaded);
    }
}
