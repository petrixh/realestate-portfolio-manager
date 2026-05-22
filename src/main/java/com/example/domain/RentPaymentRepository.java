package com.example.domain;

import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;

@Repository
public class RentPaymentRepository extends InMemoryRepository<RentPayment> {
    @Override protected Long idOf(RentPayment entity) { return entity.getId(); }
    @Override protected void setId(RentPayment entity, Long id) { entity.setId(id); }

    public List<RentPayment> findByLeaseId(Long leaseId) {
        return findWhere(p -> leaseId.equals(p.getLeaseId())).stream()
                .sorted(Comparator.comparing(RentPayment::getDueDate))
                .toList();
    }
}
