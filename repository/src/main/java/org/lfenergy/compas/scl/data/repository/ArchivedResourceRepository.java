// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.lfenergy.compas.scl.data.entities.ArchivedResource;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ArchivedResourceRepository {

    private final EntityManager entityManager;

    @Inject
    public ArchivedResourceRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Persists the given archived resource.
     */
    public void persist(ArchivedResource resource) {
        entityManager.persist(resource);
    }

    /**
     * Returns all archived resources.
     */
    public List<ArchivedResource> listAll() {
        return entityManager.createQuery("from ArchivedResource", ArchivedResource.class)
                .getResultList();
    }

    /**
     * Returns all archived versions for the given resource UUID, newest first.
     */
    public List<ArchivedResource> findAllByResourceId(UUID resourceId) {
        return entityManager.createQuery(
                        "from ArchivedResource where resourceId = ?1 order by archivedAt desc",
                        ArchivedResource.class)
                .setParameter(1, resourceId)
                .getResultList();
    }

    /**
     * Returns the most recently archived entry for a resource, if any.
     */
    public Optional<ArchivedResource> findLatestByResourceId(UUID resourceId) {
        return entityManager.createQuery(
                        "from ArchivedResource where resourceId = ?1 order by archivedAt desc",
                        ArchivedResource.class)
                .setParameter(1, resourceId)
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst();
    }

    /**
     * Returns true if the given resource version has already been archived.
     */
    public boolean existsByResourceIdAndVersion(UUID resourceId, String version) {
        return entityManager.createQuery(
                        "select count(r) from ArchivedResource r where resourceId = ?1 and version = ?2",
                        Long.class)
                .setParameter(1, resourceId)
                .setParameter(2, version)
                .getSingleResult() > 0;
    }

    /**
     * Searches archived resources with optional filter criteria.
     * Any parameter that is {@code null} or blank is ignored.
     */
    public List<ArchivedResource> searchByFilters(String location, String name, String approver,
                                                  String contentType, String type, String voltage,
                                                  OffsetDateTime from, OffsetDateTime to) {
        Map<String, Object> params = new HashMap<>();
        StringBuilder sb = new StringBuilder("from ArchivedResource");

        appendCondition(sb, "location = :location", "location", location, params);
        if (name != null && !name.isBlank()) {
            appendCondition(sb, "lower(name) like :name", "name", "%" + name.toLowerCase() + "%", params);
        }
        if (approver != null && !approver.isBlank()) {
            appendCondition(sb, "lower(approver) like :approver", "approver",
                    "%" + approver.toLowerCase() + "%", params);
        }
        appendCondition(sb, "contentType = :contentType", "contentType", contentType, params);
        appendCondition(sb, "type = :type", "type", type, params);
        appendCondition(sb, "voltage = :voltage", "voltage", voltage, params);
        if (from != null) {
            appendCondition(sb, "archivedAt >= :from", "from", from, params);
        }
        if (to != null) {
            appendCondition(sb, "archivedAt <= :to", "to", to, params);
        }

        var query = entityManager.createQuery(sb.toString(), ArchivedResource.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }

    private void appendCondition(StringBuilder sb, String clause, String paramName,
                                 Object value, Map<String, Object> params) {
        if (value instanceof String s && (s == null || s.isBlank())) {
            return;
        }
        if (value == null) {
            return;
        }
        sb.append(params.isEmpty() ? " where " : " and ");
        sb.append(clause);
        params.put(paramName, value);
    }
}
