// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.entities;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ArchivedResourceTest {

    private ArchivedResource buildEntity(UUID id) {
        var now = OffsetDateTime.now();
        var e = new ArchivedResource();
        e.setId(id);
        e.setResourceId(UUID.randomUUID());
        e.setName("test-resource");
        e.setVersion("1.0.0");
        e.setLocationId(UUID.randomUUID().toString());
        e.setLocation("LOC-01");
        e.setNote("a note");
        e.setAuthor("alice");
        e.setApprover("bob");
        e.setType("SCD");
        e.setContentType("application/xml");
        e.setVoltage("110kV");
        e.setModifiedAt(now.minusDays(1));
        e.setArchivedAt(now);
        e.setArchivingComment("archived for release");
        return e;
    }

    // ---- defaults ----------------------------------------------------------

    @Test
    void newEntity_ThenFieldsListIsEmptyByDefault() {
        var entity = new ArchivedResource();
        assertNotNull(entity.getFields());
        assertTrue(entity.getFields().isEmpty());
    }

    // ---- equals() ----------------------------------------------------------

    @Test
    void equals_WhenSameInstance_ThenReturnsTrue() {
        var e = buildEntity(UUID.randomUUID());
        assertTrue(e.equals(e));
    }

    @Test
    void equals_WhenNull_ThenReturnsFalse() {
        var e = buildEntity(UUID.randomUUID());
        assertFalse(e.equals(null));
    }

    @Test
    void equals_WhenDifferentClass_ThenReturnsFalse() {
        var e = buildEntity(UUID.randomUUID());
        assertFalse(e.equals("string"));
    }

    @Test
    void equals_WhenAllFieldsEqual_ThenReturnsTrue() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setArchivedAt(now);
        a.setModifiedAt(now.minusDays(1));

        var b = buildEntity(id);
        b.setResourceId(a.getResourceId());
        b.setLocationId(a.getLocationId());
        b.setArchivedAt(now);
        b.setModifiedAt(now.minusDays(1));

        assertEquals(a, b);
    }

    @Test
    void equals_WhenDifferentId_ThenReturnsFalse() {
        var a = buildEntity(UUID.randomUUID());
        var b = buildEntity(UUID.randomUUID());
        b.setResourceId(a.getResourceId());
        b.setLocationId(a.getLocationId());
        b.setModifiedAt(a.getModifiedAt());
        b.setArchivedAt(a.getArchivedAt());

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentName_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setArchivedAt(now);
        a.setModifiedAt(now);

        var b = buildEntity(id);
        b.setResourceId(a.getResourceId());
        b.setLocationId(a.getLocationId());
        b.setArchivedAt(now);
        b.setModifiedAt(now);
        b.setName("different-name");

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentVersion_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setArchivedAt(now);
        a.setModifiedAt(now);

        var b = buildEntity(id);
        b.setResourceId(a.getResourceId());
        b.setLocationId(a.getLocationId());
        b.setArchivedAt(now);
        b.setModifiedAt(now);
        b.setVersion("2.0.0");

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentType_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setArchivedAt(now);
        a.setModifiedAt(now);

        var b = buildEntity(id);
        b.setResourceId(a.getResourceId());
        b.setLocationId(a.getLocationId());
        b.setArchivedAt(now);
        b.setModifiedAt(now);
        b.setType("CID");

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentAuthor_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setArchivedAt(now);
        a.setModifiedAt(now);

        var b = buildEntity(id);
        b.setResourceId(a.getResourceId());
        b.setLocationId(a.getLocationId());
        b.setArchivedAt(now);
        b.setModifiedAt(now);
        b.setAuthor("charlie");

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentFields_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setArchivedAt(now);
        a.setModifiedAt(now);

        var b = buildEntity(id);
        b.setResourceId(a.getResourceId());
        b.setLocationId(a.getLocationId());
        b.setArchivedAt(now);
        b.setModifiedAt(now);

        var tag = new ResourceTag();
        tag.setKey("k");
        tag.setValue("v");
        b.getFields().add(tag);

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentArchivingComment_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setArchivedAt(now);
        a.setModifiedAt(now);

        var b = buildEntity(id);
        b.setResourceId(a.getResourceId());
        b.setLocationId(a.getLocationId());
        b.setArchivedAt(now);
        b.setModifiedAt(now);
        b.setArchivingComment("different comment");

        assertNotEquals(a, b);
    }

    // ---- hashCode() --------------------------------------------------------

    @Test
    void hashCode_WhenEqualObjects_ThenSameHashCode() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setArchivedAt(now);
        a.setModifiedAt(now.minusDays(1));

        var b = buildEntity(id);
        b.setResourceId(a.getResourceId());
        b.setLocationId(a.getLocationId());
        b.setArchivedAt(now);
        b.setModifiedAt(now.minusDays(1));

        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void hashCode_WhenNullFields_ThenDoesNotThrow() {
        var entity = new ArchivedResource();
        assertDoesNotThrow(entity::hashCode);
    }
}
