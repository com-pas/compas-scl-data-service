// SPDX-FileCopyrightText: 2025 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.microprofile.config.inject.ConfigProperty;

public class CompasSclDataRepositoryConfiguration {

    private static final Logger LOGGER = LogManager.getLogger(CompasSclDataRepositoryConfiguration.class);

    @ConfigProperty(name = "compas.scl-data-service.features.soft-delete-enabled", defaultValue = "false")
    private boolean softDeleteEnabled;

    @Produces
    @ApplicationScoped
    public CompasSclDataRepository softDeleteCompasSclDataRepository(EntityManager entityManager) {
        if (!softDeleteEnabled) {
            LOGGER.warn("Soft delete feature is disabled, using default repository.");
            return new CompasSclDataRepository(entityManager);
        }
        LOGGER.info("Soft delete feature is enabled. Using SoftDeleteCompasSclDataRepository.");
        return new SoftDeleteCompasSclDataRepository(entityManager);
    }
}
