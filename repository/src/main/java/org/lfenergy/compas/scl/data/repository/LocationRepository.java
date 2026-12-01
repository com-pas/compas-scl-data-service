// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.hibernate.query.TypedParameterValue;
import org.hibernate.type.StandardBasicTypes;
import org.lfenergy.compas.scl.data.entities.Location;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class LocationRepository {

    private final EntityManager entityManager;

    @Inject
    public LocationRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Persists the given location.
     */
    public void persist(Location location) {
        entityManager.persist(location);
    }

    /**
     * Deletes the location with the given id.
     */
    public void delete(Location location) {
        entityManager.remove(location);
    }

    /**
     * Returns all locations.
     */
    public List<Location> listAll() {
        return entityManager.createQuery("from Location", Location.class).getResultList();
    }

    /**
     * Returns the location with the given id, if any.
     */
    public Optional<Location> findByIdOptional(UUID id) {
        return Optional.ofNullable(entityManager.find(Location.class, id));
    }

    /**
     * Returns true if another Location with the same key or name already exists.
     */
    public boolean hasDuplicateValues(String key, String name) {
        return entityManager.createQuery(
                        "select count(l) from Location l where l.key = ?1 or l.name = ?2",
                        Long.class)
                .setParameter(1, key)
                .setParameter(2, name)
                .getSingleResult() > 0;
    }

    /**
     * Returns true if another Location (different from excludeId) has the same key or name.
     */
    public boolean hasDuplicateValuesExcluding(String key, String name, UUID excludeId) {
        return entityManager.createQuery(
                        "select count(l) from Location l where (l.key = ?1 or l.name = ?2) and l.id <> ?3",
                        Long.class)
                .setParameter(1, key)
                .setParameter(2, name)
                .setParameter(3, excludeId)
                .getSingleResult() > 0;
    }

    /**
     * Returns a page of locations ordered by name.
     */
    public List<Location> listPaged(int page, int pageSize) {
        return entityManager.createQuery("from Location l order by l.name", Location.class)
                .setFirstResult(Math.multiplyExact(page, pageSize))
                .setMaxResults(pageSize)
                .getResultList();
    }

    /**
     * Returns the total number of locations.
     */
    public long countTotal() {
        return entityManager.createQuery("select count(l) from Location l", Long.class)
                .getSingleResult();
    }

    /**
     * Recalculates and persists the assignedResources counter for the given location
     * by counting distinct resource_ids in data_resource_history.
     * Should be called after every assign or unassign operation.
     */
    public void recalculateAssignedResources(UUID locationId) {
        entityManager.flush();
        entityManager.createNativeQuery(
                        "UPDATE location " +
                        "SET assigned_resources = (" +
                        "  SELECT COUNT(DISTINCT scl_file_id) " +
                        "  FROM historized_scl_file " +
                        "  WHERE location_id = :locationId" +
                        ") " +
                        "WHERE id = :locationId")
                .setParameter("locationId", new TypedParameterValue<>(StandardBasicTypes.UUID, locationId))
                .executeUpdate();
    }
}
