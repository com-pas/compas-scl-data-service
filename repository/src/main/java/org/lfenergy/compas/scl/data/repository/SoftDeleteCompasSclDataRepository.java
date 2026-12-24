// SPDX-FileCopyrightText: 2025 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository;

import jakarta.persistence.EntityManager;
import org.lfenergy.compas.scl.data.entities.SclFile;

public class SoftDeleteCompasSclDataRepository extends CompasSclDataRepository {

    public SoftDeleteCompasSclDataRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    protected void delete(SclFile file) {
        file.setDeleted(true);
    }
}
