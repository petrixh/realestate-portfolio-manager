package com.example.domain;

import org.springframework.stereotype.Repository;

@Repository
public class TenantRepository extends InMemoryRepository<Tenant> {
    @Override protected Long idOf(Tenant entity) { return entity.getId(); }
    @Override protected void setId(Tenant entity, Long id) { entity.setId(id); }
}
