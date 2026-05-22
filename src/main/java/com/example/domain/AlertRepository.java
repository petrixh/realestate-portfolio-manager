package com.example.domain;

import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;

@Repository
public class AlertRepository extends InMemoryRepository<Alert> {
    @Override protected Long idOf(Alert entity) { return entity.getId(); }
    @Override protected void setId(Alert entity, Long id) { entity.setId(id); }

    public List<Alert> findUnread() {
        return findWhere(a -> !a.isRead()).stream()
                .sorted(Comparator.comparing(Alert::getCreatedDate).reversed())
                .toList();
    }

    public List<Alert> findAllOrdered() {
        return findAllSorted(Comparator.comparing(Alert::getCreatedDate).reversed());
    }
}
