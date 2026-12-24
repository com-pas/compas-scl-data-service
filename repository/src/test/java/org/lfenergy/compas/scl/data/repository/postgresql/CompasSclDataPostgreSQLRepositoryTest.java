// SPDX-FileCopyrightText: 2021 Alliander N.V.
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository.postgresql;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lfenergy.compas.scl.data.repository.AbstractCompasSclDataRepositoryTest;
import org.lfenergy.compas.scl.data.repository.CompasSclDataRepository;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;


@ExtendWith({MockitoExtension.class, PostgreSQLServerJUnitExtension.class})
class CompasSclDataPostgreSQLRepositoryTest extends AbstractCompasSclDataRepositoryTest {

    @Override
    protected DataSource getDataSource() {
        return PostgreSQLServerJUnitExtension.getDataSource();
    }

    @Override
    protected String getDialect() {
        return PostgreSQLServerJUnitExtension.getDialect();
    }

    @Override
    protected CompasSclDataRepository createRepository(EntityManager entityManager) {
        return new CompasSclDataRepository(entityManager);
    }
}
