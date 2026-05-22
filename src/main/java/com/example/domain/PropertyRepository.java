package com.example.domain;

import org.springframework.stereotype.Repository;

@Repository
public class PropertyRepository extends InMemoryRepository<Property> {
    @Override protected Long idOf(Property entity) { return entity.getId(); }
    @Override protected void setId(Property entity, Long id) { entity.setId(id); }
}
