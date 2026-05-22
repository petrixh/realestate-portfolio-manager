package com.example.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

public abstract class InMemoryRepository<T> {
    protected final Map<Long, T> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    protected abstract Long idOf(T entity);
    protected abstract void setId(T entity, Long id);

    public synchronized T save(T entity) {
        if (idOf(entity) == null) {
            setId(entity, sequence.incrementAndGet());
        }
        store.put(idOf(entity), entity);
        return entity;
    }

    public Optional<T> findById(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(store.get(id));
    }

    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        List<T> list = findAll();
        list.sort(comparator);
        return list;
    }

    public List<T> findWhere(Predicate<T> predicate) {
        return store.values().stream().filter(predicate).toList();
    }

    public long count() { return store.size(); }

    public long countWhere(Predicate<T> predicate) {
        return store.values().stream().filter(predicate).count();
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }

    public void deleteWhere(Predicate<T> predicate) {
        store.values().removeIf(predicate);
    }

    public void update(Long id, BiConsumer<T, Void> mutator) {
        T t = store.get(id);
        if (t != null) mutator.accept(t, null);
    }

    protected <R> R mapById(Long id, Function<T, R> fn, R defaultValue) {
        T t = store.get(id);
        return t == null ? defaultValue : fn.apply(t);
    }
}
