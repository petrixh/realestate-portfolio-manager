package com.example.domain;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DocumentRepository extends InMemoryRepository<Document> {
    @Override protected Long idOf(Document entity) { return entity.getId(); }
    @Override protected void setId(Document entity, Long id) { entity.setId(id); }

    public List<Document> findByLeaseId(Long leaseId) {
        return findWhere(d -> leaseId.equals(d.getLeaseId()));
    }
}
