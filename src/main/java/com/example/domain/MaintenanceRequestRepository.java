package com.example.domain;

import org.springframework.stereotype.Repository;

@Repository
public class MaintenanceRequestRepository extends InMemoryRepository<MaintenanceRequest> {
    @Override protected Long idOf(MaintenanceRequest entity) { return entity.getId(); }
    @Override protected void setId(MaintenanceRequest entity, Long id) { entity.setId(id); }
}
