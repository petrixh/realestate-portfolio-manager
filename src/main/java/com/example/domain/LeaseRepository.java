package com.example.domain;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class LeaseRepository extends InMemoryRepository<Lease> {
    @Override protected Long idOf(Lease entity) { return entity.getId(); }
    @Override protected void setId(Lease entity, Long id) { entity.setId(id); }

    public List<Lease> findByPropertyId(Long propertyId) {
        return findWhere(l -> propertyId.equals(l.getPropertyId()));
    }

    public List<Lease> findByTenantId(Long tenantId) {
        return findWhere(l -> tenantId.equals(l.getTenantId()));
    }
}
