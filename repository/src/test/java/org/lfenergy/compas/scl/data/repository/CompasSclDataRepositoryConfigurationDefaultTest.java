// SPDX-FileCopyrightText: 2025 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0

package org.lfenergy.compas.scl.data.repository;

import io.quarkus.arc.ClientProxy;
import io.quarkus.test.component.QuarkusComponentTest;
import io.quarkus.test.component.TestConfigProperty;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@QuarkusComponentTest(CompasSclDataRepositoryConfiguration.class)
@TestConfigProperty(key = "compas.scl-data-service.features.soft-delete-enabled", value = "false")
class CompasSclDataRepositoryConfigurationDefaultTest {

    @Inject
    CompasSclDataRepository repository;

    @Test
    void whenSoftDeleteDisabled_thenReturnsDefaultRepository() {
        var unwrapped = ClientProxy.unwrap(repository);
        assertInstanceOf(CompasSclDataRepository.class, unwrapped);
        assertFalse(unwrapped instanceof SoftDeleteCompasSclDataRepository);
    }
}
