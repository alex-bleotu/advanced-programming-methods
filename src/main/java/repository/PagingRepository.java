package repository;

import domain.Entity;
import exception.RepositoryException;
import util.paging.Page;
import util.paging.Pageable;

public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    /**
     * Reads one page of entities ordered by id.
     *
     * @param pageable the page number and the page size
     * @return the page, empty when it is after the last one
     * @throws IllegalArgumentException if pageable is null
     * @throws RepositoryException if the storage fails
     */
    Page<E> findAllOnPage(Pageable pageable);
}
