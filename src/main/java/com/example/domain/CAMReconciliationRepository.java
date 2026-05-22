package com.example.domain;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CAMReconciliationRepository extends InMemoryRepository<CAMReconciliation> {
    @Override protected Long idOf(CAMReconciliation entity) { return entity.getId(); }
    @Override protected void setId(CAMReconciliation entity, Long id) { entity.setId(id); }

    public List<CAMReconciliation> findByLeaseId(Long leaseId) {
        return findWhere(c -> leaseId.equals(c.getLeaseId()));
    }

    public Optional<CAMReconciliation> findByLeaseAndYear(Long leaseId, Integer fiscalYear) {
        return findWhere(c -> leaseId.equals(c.getLeaseId()) && fiscalYear.equals(c.getFiscalYear()))
                .stream().findFirst();
    }
}
