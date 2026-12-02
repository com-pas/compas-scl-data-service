// SPDX-FileCopyrightText: 2026 Alliander N.V.
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.lfenergy.compas.scl.data.entities.SclFileGroup;

import java.util.List;

@ApplicationScoped
public class SclFileGroupRepository {

    private final EntityManager entityManager;

    @Inject
    public SclFileGroupRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Returns all SCL file groups.
     */
    public List<SclFileGroup> listAll() {
        return entityManager.createQuery("from SclFileGroup order by name", SclFileGroup.class)
                .getResultList();
    }

    /**
     * Returns true if an SCL file group with the given code exists.
     */
    public boolean doesCodeExist(String code) {
        return entityManager.createQuery("select count(g) from SclFileGroup g where code = ?1", Long.class)
                .setParameter(1, code)
                .getSingleResult() > 0;
    }
}
