package repository;

import domain.Entity;
import exception.EntityNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public interface Repository<ID, E extends Entity<ID>> {

    Optional<E> findOne(ID id);

    List<E> findAll();

    default List<E> findAll(Predicate<E> filter) {
        if (filter == null) {
            throw new IllegalArgumentException("The filter must not be null");
        }

        return findAll().stream().filter(filter).collect(Collectors.toList());
    }

    default E getOrThrow(ID id) {
        return findOne(id).orElseThrow(() -> new EntityNotFoundException("No entity with id " + id));
    }

    E save(E entity);

    E delete(ID id);

    E update(E entity);
}
