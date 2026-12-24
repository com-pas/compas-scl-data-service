// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.entities;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PluginsCustomResourceTest {

    private PluginsCustomResource buildEntity(UUID id) {
        var entity = new PluginsCustomResource();
        entity.setId(id);
        entity.setType("SCD");
        entity.setTenant("default");
        entity.setName("test-plugin");
        entity.setDescription("A test plugin resource");
        entity.setContentType("application/xml");
        entity.setContent("<plugin/>");
        entity.setVersion("1.0.0");
        entity.setDataCompatibilityVersion("1.0");
        entity.setUploadedAt(OffsetDateTime.now());
        return entity;
    }

    // ---- defaults ----------------------------------------------------------

    @Test
    void newEntity_ThenTenantDefaultsToDefault() {
        var entity = new PluginsCustomResource();
        assertEquals("default", entity.getTenant());
    }

    // ---- equals() ----------------------------------------------------------

    @Test
    void equals_WhenSameInstance_ThenReturnsTrue() {
        var entity = buildEntity(UUID.randomUUID());
        assertEquals(entity, entity);
    }

    @Test
    void equals_WhenNull_ThenReturnsFalse() {
        var entity = buildEntity(UUID.randomUUID());
        assertNotEquals(null, entity);
    }

    @Test
    void equals_WhenDifferentType_ThenReturnsFalse() {
        var entity = buildEntity(UUID.randomUUID());
        assertNotEquals("string", entity);
    }

    @Test
    void equals_WhenAllFieldsEqual_ThenReturnsTrue() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setUploadedAt(now);

        var b = buildEntity(id);
        b.setUploadedAt(now);

        assertEquals(a, b);
    }

    @Test
    void equals_WhenDifferentId_ThenReturnsFalse() {
        var now = OffsetDateTime.now();

        var a = buildEntity(UUID.randomUUID());
        a.setUploadedAt(now);

        var b = buildEntity(UUID.randomUUID());
        b.setUploadedAt(now);

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentType_FieldValue_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setUploadedAt(now);

        var b = buildEntity(id);
        b.setType("ICD");
        b.setUploadedAt(now);

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentTenant_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setUploadedAt(now);

        var b = buildEntity(id);
        b.setTenant("other-tenant");
        b.setUploadedAt(now);

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentName_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setUploadedAt(now);

        var b = buildEntity(id);
        b.setName("other-plugin");
        b.setUploadedAt(now);

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentContent_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setUploadedAt(now);

        var b = buildEntity(id);
        b.setContent("<other/>");
        b.setUploadedAt(now);

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentVersion_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setUploadedAt(now);

        var b = buildEntity(id);
        b.setVersion("2.0.0");
        b.setUploadedAt(now);

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentDataCompatibilityVersion_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setUploadedAt(now);

        var b = buildEntity(id);
        b.setDataCompatibilityVersion("2.0");
        b.setUploadedAt(now);

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentDescription_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setUploadedAt(now);

        var b = buildEntity(id);
        b.setDescription("different description");
        b.setUploadedAt(now);

        assertNotEquals(a, b);
    }

    @Test
    void equals_WhenDifferentContentType_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setUploadedAt(now);

        var b = buildEntity(id);
        b.setContentType("application/json");
        b.setUploadedAt(now);

        assertNotEquals(a, b);
    }

    // ---- hashCode() --------------------------------------------------------

    @Test
    void hashCode_WhenEqualObjects_ThenSameHashCode() {
        var id = UUID.randomUUID();
        var now = OffsetDateTime.now();

        var a = buildEntity(id);
        a.setUploadedAt(now);

        var b = buildEntity(id);
        b.setUploadedAt(now);

        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void hashCode_WhenDifferentId_ThenDifferentHashCode() {
        var now = OffsetDateTime.now();

        var a = buildEntity(UUID.randomUUID());
        a.setUploadedAt(now);

        var b = buildEntity(UUID.randomUUID());
        b.setUploadedAt(now);

        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void hashCode_WhenNullFields_ThenDoesNotThrow() {
        var entity = new PluginsCustomResource();
        assertDoesNotThrow(entity::hashCode);
    }
}
