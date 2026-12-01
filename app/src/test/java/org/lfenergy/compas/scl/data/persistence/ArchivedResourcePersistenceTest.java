// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.persistence;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.lfenergy.compas.scl.data.entities.ArchivedResource;
import org.lfenergy.compas.scl.data.entities.ResourceTag;
import org.lfenergy.compas.scl.data.repository.ArchivedResourceRepository;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
class ArchivedResourcePersistenceTest {

    @Inject
    ArchivedResourceRepository archivedResourceRepository;

    @Inject
    EntityManager entityManager;

    @Test
    @TestTransaction
    void persistAndLoadArchivedResource_WithTags_UsesArchivedResourceTables() {
        entityManager.createNativeQuery("DELETE FROM archived_resource_tag").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM archived_resource").executeUpdate();

        UUID resourceId = UUID.randomUUID();

        ArchivedResource entity = new ArchivedResource();
        entity.setResourceId(resourceId);
        entity.setName("archive.pdf");
        entity.setVersion("1.0.0");
        entity.setAuthor("alice");
        entity.setType("SCD");
        entity.setContentType("application/pdf");
        entity.setModifiedAt(OffsetDateTime.now().minusDays(1));
        entity.setArchivedAt(OffsetDateTime.now());
        entity.setArchivingComment("retention copy");

        ResourceTag tag = new ResourceTag();
        tag.setKey("documentType");
        tag.setValue("manual");
        entity.getFields().add(tag);

        archivedResourceRepository.persist(entity);
        entityManager.flush();
        entityManager.clear();

        var results = archivedResourceRepository.findAllByResourceId(resourceId);

        assertEquals(1, results.size());
        ArchivedResource persisted = results.get(0);
        assertNotNull(persisted.getId());
        assertEquals("archive.pdf", persisted.getName());
        assertEquals("retention copy", persisted.getArchivingComment());
        assertEquals(1, persisted.getFields().size());
        assertEquals("documentType", persisted.getFields().get(0).getKey());
        assertEquals("manual", persisted.getFields().get(0).getValue());
    }
}