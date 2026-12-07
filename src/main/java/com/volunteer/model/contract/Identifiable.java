package com.volunteer.model.contract;

/**
 * Contract for domain entities that possess a typed primary identifier.
 *
 * @param <ID> the identifier type (e.g., Long, String)
 */
public interface Identifiable<ID> {

    /**
     * Returns the unique identifier for this entity.
     */
    ID getId();

    /**
     * Assigns the unique identifier for this entity.
     */
    void setId(ID id);
}
