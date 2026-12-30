package com.stageflow.dto.mapper;

import java.util.Collection;
import java.util.List;

/** Contrat commun de mapping. Implémentations ciblées après réception des entités JPA. */
@FunctionalInterface
public interface ReadMapper<E,D> {
    D toDto(E entity);
    default List<D> toDtos(Collection<E> entities) {
        return entities.stream().map(this::toDto).toList();
    }
}
