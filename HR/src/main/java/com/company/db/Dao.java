package com.company.db;

import com.company.exception.DatabaseException;
import java.util.List;

/**
 * Generic contract for the data access objects of the system.
 * Every DAO can save, list and delete entities of one type.
 *
 * @param <T> the entity type handled by the DAO
 */
public interface Dao<T> {

    /**
     * Inserts a new entity into the database.
     *
     * @param entity the entity to store
     * @throws DatabaseException if the insert fails
     */
    void save(T entity) throws DatabaseException;

    /**
     * Loads all entities of this type.
     *
     * @return the list of entities (empty if there are none)
     * @throws DatabaseException if the query fails
     */
    List<T> findAll() throws DatabaseException;

    /**
     * Deletes an entity by its id.
     *
     * @param id the database id of the entity
     * @throws DatabaseException if the delete fails
     */
    void delete(int id) throws DatabaseException;
}
