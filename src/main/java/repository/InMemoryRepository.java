package repository;

import domain.Entity;
import exception.DuplicateEntityException;
import exception.EntityNotFoundException;
import validator.Validator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID, E> {

    private final Map<ID, E> entities = new LinkedHashMap<>();

    private final Validator<E> validator;

    public InMemoryRepository(Validator<E> validator) {
        this.validator = validator;
    }

    @Override
    public Optional<E> findOne(ID id) {
        checkId(id);

        return Optional.ofNullable(entities.get(id));
    }

    @Override
    public List<E> findAll() {
        return new ArrayList<>(entities.values());
    }

    @Override
    public E save(E entity) {
        checkEntity(entity);

        E prepared = assignId(entity);
        validator.validate(prepared);

        if (entities.containsKey(prepared.getId())) {
            throw new DuplicateEntityException("An entity with id " + prepared.getId() + " already exists");
        }

        entities.put(prepared.getId(), prepared);

        return prepared;
    }

    protected E assignId(E entity) {
        return entity;
    }

    @Override
    public E delete(ID id) {
        checkId(id);

        return Optional.ofNullable(entities.remove(id))
            .orElseThrow(() -> new EntityNotFoundException("No entity with id " + id));
    }

    @Override
    public E update(E entity) {
        checkEntity(entity);
        checkId(entity.getId());
        validator.validate(entity);

        if (!entities.containsKey(entity.getId())) {
            return entity;
        }

        entities.put(entity.getId(), entity);

        return null;
    }

    private void checkId(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("The id must not be null");
        }
    }

    private void checkEntity(E entity) {
        if (entity == null) {
            throw new IllegalArgumentException("The entity must not be null");
        }
    }
}
