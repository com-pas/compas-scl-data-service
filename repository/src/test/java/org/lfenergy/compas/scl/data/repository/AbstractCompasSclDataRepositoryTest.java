// SPDX-FileCopyrightText: 2021 Alliander N.V.
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository;

import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.lfenergy.compas.scl.data.entities.HistorizedSclFile;
import org.lfenergy.compas.scl.data.entities.Location;
import org.lfenergy.compas.scl.data.entities.SclFile;
import org.lfenergy.compas.scl.data.exception.CompasNoDataFoundException;
import org.lfenergy.compas.scl.data.model.Version;
import org.lfenergy.compas.scl.extensions.model.SclFileType;

import javax.sql.DataSource;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.lfenergy.compas.scl.data.exception.CompasSclDataServiceErrorCode.NO_DATA_FOUND_ERROR_CODE;

public abstract class AbstractCompasSclDataRepositoryTest {
    protected static final String TYPE = SclFileType.SCD.toString();

    // Use different types, so tests don't conflict with each other.
    protected static final String LIST1_TYPE = SclFileType.CID.toString();

    protected SessionFactory factory;
    protected EntityManager entityManager;
    protected CompasSclDataRepository repository;

    protected abstract DataSource getDataSource();
    protected abstract String getDialect();
    protected abstract CompasSclDataRepository createRepository(EntityManager entityManager);

    @BeforeEach
    protected void setUp() {
        var configuration = new Configuration()
                .addAnnotatedClass(SclFile.class)
                .addAnnotatedClass(HistorizedSclFile.class)
                .addAnnotatedClass(Location.class)
                .setProperty("hibernate.dialect", getDialect());
        configuration.getProperties().put("hibernate.connection.datasource", getDataSource());

        factory = configuration.buildSessionFactory();
        entityManager = factory.createEntityManager();
        entityManager.getTransaction().begin();
        repository = createRepository(entityManager);
    }

    @AfterEach
    protected void tearDown() {
        if (entityManager != null) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
        if (factory != null) {
            factory.close();
        }
    }

    @Test
    void list_WhenCalledOnEmptyDatabase_ThenNoRecordsReturned() {
        var items = repository.list(LIST1_TYPE);

        assertNotNull(items);
        assertEquals(0, items.size());
    }

    @Test
    void list_WhenMultipleVersionsExist_ThenOnlyLatestVersionReturned() {
        UUID uuid = UUID.randomUUID();
        UUID uuid2 = UUID.randomUUID();
        Version version1 = new Version(1, 0, 0);
        Version version2 = new Version(2, 0, 0);

        repository.create(TYPE, uuid, "Old name", "<SCL/>", version1, "tester", List.of("old label"));
        repository.create(TYPE, uuid, "New name", "<SCL/>", version2, "tester", List.of("new label"));
        repository.create(TYPE, uuid2, "Second old name", "<SCL/>", version1, "tester", List.of("second old label"));
        repository.create(TYPE, uuid2, "Second new name", "<SCL/>", version2, "tester", List.of("second new label"));

        var items = repository.list(TYPE);

        assertNotNull(items);
        assertEquals(2, items.size());

        assertEquals(uuid.toString(), items.get(0).getId());
        assertEquals("New name", items.get(0).getName());
        assertEquals(version2.toString(), items.get(0).getVersion());
        assertEquals(List.of("new label"), items.get(0).getLabels());

        assertEquals(uuid2.toString(), items.get(1).getId());
        assertEquals("Second new name", items.get(1).getName());
        assertEquals(version2.toString(), items.get(1).getVersion());
        assertEquals(List.of("second new label"), items.get(1).getLabels());
    }

    @Test
    void listVersionsByUUID_WhenCalledWithUnknownID_ThenNothingReturned() {
        var uuid = UUID.randomUUID();

        var items = repository.listVersionsByUUID(TYPE, uuid);

        assertNotNull(items);
        assertEquals(0, items.size());
    }

    @Test
    void listVersionsByUUID_WhenMultipleVersionsExist_ThenAllVersionsReturned() {
        UUID uuid = UUID.randomUUID();
        Version version1 = new Version(1, 0, 0);
        Version version2 = new Version(2, 0, 0);
        var changedAt1 = OffsetDateTime.parse("2026-01-02T03:04:05Z");
        var changedAt2 = changedAt1.plusSeconds(5);

        repository.create(TYPE, uuid, "Old name", "<SCL/>", version1, "Alice", List.of());
        repository.create(TYPE, uuid, "New name", "<SCL/>", version2, "Bob", List.of());

        var history = new HistorizedSclFileRepository(entityManager);
        history.createEntry(uuid, version1, "application/xml", "old.scd", "Initial version");
        history.createEntry(uuid, version2, "application/xml", "new.scd", "Updated version");
        entityManager.flush();
        entityManager.createQuery("update HistorizedSclFile set changedAt = ?1 where filename = ?2")
                .setParameter(1, changedAt1)
                .setParameter(2, "old.scd")
                .executeUpdate();
        entityManager.createQuery("update HistorizedSclFile set changedAt = ?1 where filename = ?2")
                .setParameter(1, changedAt2)
                .setParameter(2, "new.scd")
                .executeUpdate();
        entityManager.clear();

        var items = repository.listVersionsByUUID(TYPE, uuid);

        assertNotNull(items);
        assertEquals(2, items.size());

        assertEquals(uuid.toString(), items.get(0).getId());
        assertEquals("Old name", items.get(0).getName());
        assertEquals(version1.toString(), items.get(0).getVersion());
        assertEquals("Alice", items.get(0).getWho());
        assertEquals(changedAt1.toInstant(), OffsetDateTime.parse(items.get(0).getWhen()).toInstant());
        assertEquals("Initial version", items.get(0).getWhat());

        assertEquals(uuid.toString(), items.get(1).getId());
        assertEquals("New name", items.get(1).getName());
        assertEquals(version2.toString(), items.get(1).getVersion());
        assertEquals("Bob", items.get(1).getWho());
        assertEquals(changedAt2.toInstant(), OffsetDateTime.parse(items.get(1).getWhen()).toInstant());
        assertEquals("Updated version", items.get(1).getWhat());
    }

    @Test
    void listVersionsByUUID_WhenNoHistoryExists_ThenFileFallbackReturned() {
        UUID uuid = UUID.randomUUID();
        Version version1 = new Version(1, 0, 0);
        Version version2 = new Version(2, 0, 0);

        repository.create(TYPE, uuid, "Old name", "<SCL/>", version1, "Alice", List.of());
        repository.create(TYPE, uuid, "New name", "<SCL/>", version2, "Bob", List.of());

        var files = entityManager.createQuery(
                        "from SclFile f where f.id.id = :id order by f.id.majorVersion",
                        SclFile.class)
                .setParameter("id", uuid)
                .getResultList();
        var items = repository.listVersionsByUUID(TYPE, uuid);

        assertNotNull(items);
        assertEquals(2, items.size());

        assertEquals(uuid.toString(), items.get(0).getId());
        assertEquals("Old name", items.get(0).getName());
        assertEquals(version1.toString(), items.get(0).getVersion());
        assertEquals("Alice", items.get(0).getWho());
        assertEquals(files.get(0).getCreationDate().withNano(0).atZone(ZoneId.systemDefault()).toInstant(),
                OffsetDateTime.parse(items.get(0).getWhen()).toInstant());
        assertEquals("", items.get(0).getWhat());

        assertEquals(uuid.toString(), items.get(1).getId());
        assertEquals("New name", items.get(1).getName());
        assertEquals(version2.toString(), items.get(1).getVersion());
        assertEquals("Bob", items.get(1).getWho());
        assertEquals(files.get(1).getCreationDate().withNano(0).atZone(ZoneId.systemDefault()).toInstant(),
                OffsetDateTime.parse(items.get(1).getWhen()).toInstant());
        assertEquals("", items.get(1).getWhat());
    }

    @Test
    void findByUUID_WhenCalledWithUnknownUUID_ThenExceptionIsThrown() {
        var uuid = UUID.randomUUID();

        var exception = assertThrows(CompasNoDataFoundException.class,
                () -> repository.findByUUID(TYPE, uuid));
        assertEquals(NO_DATA_FOUND_ERROR_CODE, exception.getErrorCode());
    }

    @Test
    void findByUUID_WhenMultipleVersionsExist_ThenLatestVersionReturned() {
        UUID uuid = UUID.randomUUID();
        Version version1 = new Version(1, 0, 0);
        Version version2 = new Version(2, 0, 0);
        var latestScl = "<SCL version=\"2.0.0\"/>";

        repository.create(TYPE, uuid, "Old name", "<SCL version=\"1.0.0\"/>", version1, "Alice", List.of());
        repository.create(TYPE, uuid, "New name", latestScl, version2, "Bob", List.of());

        var scl = repository.findByUUID(TYPE, uuid);

        assertNotNull(scl);
        assertEquals(latestScl, scl);
    }

    @Test
    void findByUUID_WhenCalledWithVersion_ThenRequestedVersionReturned() {
        UUID uuid = UUID.randomUUID();
        Version version1 = new Version(1, 0, 0);
        Version version2 = new Version(2, 0, 0);
        var scl1 = "<SCL version=\"1.0.0\"/>";
        var scl2 = "<SCL version=\"2.0.0\"/>";

        repository.create(TYPE, uuid, "Old name", scl1, version1, "Alice", List.of());
        repository.create(TYPE, uuid, "New name", scl2, version2, "Bob", List.of());

        assertEquals(scl1, repository.findByUUID(TYPE, uuid, version1));
        assertEquals(scl2, repository.findByUUID(TYPE, uuid, version2));
    }

    @Test
    void findMetaInfoByUUID_WhenCalledWithUnknownUUID_ThenExceptionIsThrown() {
        var uuid = UUID.randomUUID();

        var exception = assertThrows(CompasNoDataFoundException.class,
                () -> repository.findMetaInfoByUUID(TYPE, uuid));
        assertEquals(NO_DATA_FOUND_ERROR_CODE, exception.getErrorCode());
    }

    @Test
    void findMetaInfoByUUID_WhenMultipleVersionsExist_ThenLatestVersionReturned() {
        UUID uuid = UUID.randomUUID();
        Version version1 = new Version(1, 0, 0);
        Version version2 = new Version(2, 0, 0);

        repository.create(TYPE, uuid, "Old name", "<SCL/>", version1, "Alice", List.of());
        repository.create(TYPE, uuid, "New name", "<SCL/>", version2, "Bob", List.of());

        var item = repository.findMetaInfoByUUID(TYPE, uuid);

        assertNotNull(item);
        assertEquals(uuid.toString(), item.getId());
        assertEquals("New name", item.getName());
        assertEquals(version2.toString(), item.getVersion());
    }

    @Test
    void hasDuplicateSclName_MatchesLatestVersionByExactNameAndType() {
        UUID uuid = UUID.randomUUID();
        repository.create(TYPE, uuid, "Old name", "<SCL/>", new Version(1, 0, 0), "tester", List.of());
        repository.create(TYPE, uuid, "New name", "<SCL/>", new Version(2, 0, 0), "tester", List.of());

        assertTrue(repository.hasDuplicateSclName(TYPE, "New name"));
        assertFalse(repository.hasDuplicateSclName(TYPE, "Old name"));
        assertFalse(repository.hasDuplicateSclName(TYPE, "new name"));
        assertFalse(repository.hasDuplicateSclName(LIST1_TYPE, "New name"));
        assertFalse(repository.hasDuplicateSclName(TYPE, null));
    }

    @Test
    void delete_WhenAllVersionsExist_ThenAllVersionsDeleted() {
        UUID uuid = UUID.randomUUID();
        Version version1 = new Version(1, 0, 0);
        Version version2 = new Version(2, 0, 0);

        repository.create(TYPE, uuid, "TestName", "<SCL></SCL>", version1, "tester", List.of("label"));
        repository.create(TYPE, uuid, "TestName", "<SCL></SCL>", version2, "tester", List.of("label"));

        repository.delete(TYPE, uuid);
        entityManager.clear();

        var items = repository.listVersionsByUUID(TYPE, uuid);
        assertEquals(0, items.size(), "Deleted versions should not be listed");

        var files = entityManager.createQuery(
                        "from SclFile f where f.id.id = :id and f.type = :type", SclFile.class)
                .setParameter("id", uuid)
                .setParameter("type", TYPE)
                .getResultList();

        if (repository instanceof SoftDeleteCompasSclDataRepository) {
            assertEquals(2, files.size(), "Soft-deleted versions should remain in the database");
            assertTrue(files.stream().allMatch(SclFile::isDeleted), "All versions should be marked as deleted");
        } else {
            assertEquals(0, files.size(), "Hard-deleted versions should be removed from the database");
        }
    }

    @Test
    void delete_WhenCalledWithVersion_ThenOnlyRequestedVersionDeleted() {
        UUID uuid = UUID.randomUUID();
        Version version1 = new Version(1, 0, 0);
        Version version2 = new Version(2, 0, 0);

        repository.create(TYPE, uuid, "TestName", "<SCL></SCL>", version1, "tester", List.of("label"));
        repository.create(TYPE, uuid, "TestName", "<SCL></SCL>", version2, "tester", List.of("label"));

        repository.delete(TYPE, uuid, version1);
        entityManager.clear();

        var items = repository.listVersionsByUUID(TYPE, uuid);
        assertEquals(1, items.size(), "Only one version should remain");
        assertEquals(version2.toString(), items.get(0).getVersion(), "Remaining version should be version2");

        var files = entityManager.createQuery(
                        "from SclFile f where f.id.id = :id and f.type = :type order by f.id.majorVersion", SclFile.class)
                .setParameter("id", uuid)
                .setParameter("type", TYPE)
                .getResultList();

        if (repository instanceof SoftDeleteCompasSclDataRepository) {
            assertEquals(2, files.size(), "Soft-deleted version should remain in the database");
            assertEquals(version1.toString(), files.get(0).getId().version());
            assertTrue(files.get(0).isDeleted(), "Requested version should be marked as deleted");
            assertEquals(version2.toString(), files.get(1).getId().version());
            assertFalse(files.get(1).isDeleted(), "Other version should not be marked as deleted");
        } else {
            assertEquals(1, files.size(), "Hard-deleted version should be removed from the database");
            assertEquals(version2.toString(), files.get(0).getId().version());
            assertFalse(files.get(0).isDeleted(), "Other version should not be marked as deleted");
        }
    }
}
