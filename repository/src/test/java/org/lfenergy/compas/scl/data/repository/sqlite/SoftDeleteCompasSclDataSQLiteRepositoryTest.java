// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository.sqlite;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lfenergy.compas.scl.data.repository.AbstractCompasSclDataRepositoryTest;
import org.lfenergy.compas.scl.data.repository.CompasSclDataRepository;
import org.lfenergy.compas.scl.data.repository.SoftDeleteCompasSclDataRepository;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;


@ExtendWith({MockitoExtension.class, SQLiteServerJUnitExtension.class})
class SoftDeleteCompasSclDataSQLiteRepositoryTest extends AbstractCompasSclDataRepositoryTest {

    @Override
    protected DataSource getDataSource() {
        return SQLiteServerJUnitExtension.getDataSource();
    }

    @Override
    protected String getDialect() {
        return SQLiteServerJUnitExtension.getDialect();
    }

    @Override
    protected CompasSclDataRepository createRepository(EntityManager entityManager) {
        return new SoftDeleteCompasSclDataRepository(entityManager);
    }
}
