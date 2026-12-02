// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lfenergy.compas.scl.data.entities.HistorizedSclFile;
import org.lfenergy.compas.scl.data.entities.Location;
import org.lfenergy.compas.scl.data.entities.SclFile;
import org.lfenergy.compas.scl.data.entities.SclFileId;
import org.lfenergy.compas.scl.data.model.Version;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Answers;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistorizedSclFileRepositoryTest {

    @Mock
    private EntityManager entityManager;

    @Mock(answer = Answers.RETURNS_SELF)
    private TypedQuery<HistorizedSclFile> query;

    @Mock(answer = Answers.RETURNS_SELF)
    private TypedQuery<Long> countQuery;

    @Mock(answer = Answers.RETURNS_SELF)
    private Query mutationQuery;

    private HistorizedSclFileRepository repository;

    @BeforeEach
    void setUp() {
        repository = new HistorizedSclFileRepository(entityManager);
    }

    // ---- createEntry -------------------------------------------------------

    @Test
    void createEntry_WhenCalled_ThenPersistsHistorizedSclFileWithCorrectFields() {
        var sclFileId = UUID.randomUUID();
        var version = new Version(1, 2, 3);
        var sclFileProxy = new SclFile();
        when(entityManager.getReference(eq(SclFile.class), any(SclFileId.class))).thenReturn(sclFileProxy);

        repository.createEntry(sclFileId, version, "application/xml", "file.scd", "initial comment");

        var captor = ArgumentCaptor.forClass(HistorizedSclFile.class);
        verify(entityManager).persist(captor.capture());
        var persisted = captor.getValue();
        assertSame(sclFileProxy, persisted.getSclFile());
        assertEquals("application/xml", persisted.getContentType());
        assertEquals("file.scd", persisted.getFilename());
        assertEquals("initial comment", persisted.getComment());
    }

    @Test
    void createEntry_WhenCalled_ThenSclFileIdIsBuiltFromVersionComponents() {
        var sclFileId = UUID.randomUUID();
        var version = new Version(2, 5, 7);
        when(entityManager.getReference(eq(SclFile.class), any(SclFileId.class))).thenReturn(new SclFile());

        repository.createEntry(sclFileId, version, "application/xml", "file.scd", null);

        var keyCaptor = ArgumentCaptor.forClass(SclFileId.class);
        verify(entityManager).getReference(eq(SclFile.class), keyCaptor.capture());
        var key = keyCaptor.getValue();
        assertEquals(sclFileId, key.getId());
        assertEquals((short) 2, key.getMajorVersion());
        assertEquals((short) 5, key.getMinorVersion());
        assertEquals((short) 7, key.getPatchVersion());
    }

    // ---- findAllLatest -----------------------------------------------------

    @Test
    void findAllLatest_WhenCalled_ThenReturnsQueryResults() {
        var entry = new HistorizedSclFile();
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(entry));

        var result = repository.findAllLatest();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertSame(entry, result.get(0));
    }

    @Test
    void findAllLatest_WhenCalled_ThenQueryContainsMaxChangedAtSubquery() {
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.findAllLatest();

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        var hql = captor.getValue();
        assertTrue(hql.contains("from HistorizedSclFile r"), "Query should select HistorizedSclFile");
        assertTrue(hql.contains("max(r2.changedAt)"), "Query should use max(changedAt) for latest");
    }

    // ---- searchLatest - query building logic --------------------------------

    @Test
    void searchLatest_WhenNoFiltersProvided_ThenOnlyBaseQueryIsBuilt() {
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchLatest(null, null, null, null, null, null);

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        var hql = captor.getValue();
        assertFalse(hql.contains(":type"), "No type filter expected");
        assertFalse(hql.contains(":name"), "No name filter expected");
        assertFalse(hql.contains(":locationId"), "No locationId filter expected");
        assertFalse(hql.contains(":author"), "No author filter expected");
        assertFalse(hql.contains(":from"), "No from filter expected");
        assertFalse(hql.contains(":to"), "No to filter expected");
    }

    @Test
    void searchLatest_WhenBlankFiltersProvided_ThenNoFiltersApplied() {
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchLatest("  ", "  ", "  ", "  ", null, null);

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        var hql = captor.getValue();
        assertFalse(hql.contains(":type"));
        assertFalse(hql.contains(":name"));
        assertFalse(hql.contains(":locationId"));
        assertFalse(hql.contains(":author"));
    }

    @Test
    void searchLatest_WhenTypeFilterProvided_ThenTypeConditionIsAdded() {
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchLatest("SCD", null, null, null, null, null);

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        assertTrue(captor.getValue().contains("r.sclFile.type = :type"));
        verify(query).setParameter("type", "SCD");
    }

    @Test
    void searchLatest_WhenNameFilterProvided_ThenNameConditionIsAddedWithLowercase() {
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchLatest(null, "Substation", null, null, null, null);

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        assertTrue(captor.getValue().contains("lower(r.sclFile.name) like :name"));
        verify(query).setParameter("name", "%substation%");
    }

    @Test
    void searchLatest_WhenLocationIdFilterProvided_ThenLocationConditionIsAdded() {
        var locationId = UUID.randomUUID();
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchLatest(null, null, locationId.toString(), null, null, null);

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        assertTrue(captor.getValue().contains("r.location.id = :locationId"));
        verify(query).setParameter("locationId", locationId);
    }

    @Test
    void searchLatest_WhenAuthorFilterProvided_ThenAuthorConditionIsAddedWithLowercase() {
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchLatest(null, null, null, "Alice", null, null);

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        assertTrue(captor.getValue().contains("lower(r.sclFile.createdBy) like :author"));
        verify(query).setParameter("author", "%alice%");
    }

    @Test
    void searchLatest_WhenFromFilterProvided_ThenFromConditionIsAdded() {
        var from = OffsetDateTime.now().minusDays(7);
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchLatest(null, null, null, null, from, null);

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        assertTrue(captor.getValue().contains("r.changedAt >= :from"));
        verify(query).setParameter("from", from);
    }

    @Test
    void searchLatest_WhenToFilterProvided_ThenToConditionIsAdded() {
        var to = OffsetDateTime.now();
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchLatest(null, null, null, null, null, to);

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        assertTrue(captor.getValue().contains("r.changedAt <= :to"));
        verify(query).setParameter("to", to);
    }

    @Test
    void searchLatest_WhenAllFiltersProvided_ThenAllConditionsAreAdded() {
        var locationId = UUID.randomUUID();
        var from = OffsetDateTime.now().minusDays(7);
        var to = OffsetDateTime.now();
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchLatest("SCD", "sub", locationId.toString(), "alice", from, to);

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        var hql = captor.getValue();
        assertTrue(hql.contains(":type"));
        assertTrue(hql.contains(":name"));
        assertTrue(hql.contains(":locationId"));
        assertTrue(hql.contains(":author"));
        assertTrue(hql.contains(":from"));
        assertTrue(hql.contains(":to"));
    }

    @Test
    void searchLatest_WhenCalled_ThenQueryEndsWithOrderByName() {
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchLatest(null, null, null, null, null, null);

        var captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(HistorizedSclFile.class));
        assertTrue(captor.getValue().trim().endsWith("order by r.sclFile.name"));
    }

    @Test
    void findAllBySclFileId_WhenCalled_ThenUsesTypedQueryWithFetches() {
        var sclFileId = UUID.randomUUID();
        var entry = new HistorizedSclFile();
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(entry));

        var result = repository.findAllBySclFileId(sclFileId);

        assertEquals(1, result.size());
        assertSame(entry, result.get(0));
        verify(entityManager).createQuery(contains("sclFile.id.id = ?1"), eq(HistorizedSclFile.class));
        verify(query).setParameter(1, sclFileId);
    }

    @Test
    void findLatestBySclFileId_WhenCalled_ThenUsesTypedQueryWithFetches() {
        var sclFileId = UUID.randomUUID();
        var entry = new HistorizedSclFile();
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(entry));

        var result = repository.findLatestBySclFileId(sclFileId);

        assertTrue(result.isPresent());
        assertSame(entry, result.get());
        verify(entityManager).createQuery(contains("sclFile.id.id = ?1"), eq(HistorizedSclFile.class));
        verify(query).setParameter(1, sclFileId);
        verify(query).setMaxResults(1);
    }

    @Test
    void countBySclFileId_WhenCalled_ThenUsesTypedCount() {
        var sclFileId = UUID.randomUUID();
        when(entityManager.createQuery("select count(r) from HistorizedSclFile r where r.sclFile.id.id = ?1", Long.class))
                .thenReturn(countQuery);
        when(countQuery.getSingleResult()).thenReturn(3L);

        var result = repository.countBySclFileId(sclFileId);

        assertEquals(3L, result);
        verify(countQuery).setParameter(1, sclFileId);
    }

    @Test
    void markArchived_WhenCalled_ThenBindsSclFileIdAndVersionComponents() {
        var sclFileId = UUID.randomUUID();
        when(entityManager.createQuery(
                "update HistorizedSclFile set archived = true where sclFile.id.id = ?1 " +
                        "and sclFile.id.majorVersion = ?2 and sclFile.id.minorVersion = ?3 " +
                        "and sclFile.id.patchVersion = ?4"))
                .thenReturn(mutationQuery);
        when(mutationQuery.executeUpdate()).thenReturn(2);

        assertEquals(2L, repository.markArchived(sclFileId, new Version(2, 3, 4)));

        verify(mutationQuery).setParameter(1, sclFileId);
        verify(mutationQuery).setParameter(2, 2);
        verify(mutationQuery).setParameter(3, 3);
        verify(mutationQuery).setParameter(4, 4);
        verify(mutationQuery).executeUpdate();
    }

    @Test
    void assignToLocation_WhenCalled_ThenExecutesBulkUpdate() {
        var sclFileId = UUID.randomUUID();
        var location = new Location();
        location.setId(UUID.randomUUID());
        when(entityManager.createQuery("update HistorizedSclFile set location = ?1 where sclFile.id.id = ?2"))
                .thenReturn(mutationQuery);

        repository.assignToLocation(sclFileId, location);

        verify(mutationQuery).setParameter(1, location);
        verify(mutationQuery).setParameter(2, sclFileId);
        verify(mutationQuery).executeUpdate();
    }

    @Test
    void unassignFromLocation_WhenCalled_ThenExecutesBulkUpdate() {
        var sclFileId = UUID.randomUUID();
        var locationId = UUID.randomUUID();
        when(entityManager.createQuery("update HistorizedSclFile set location = null where sclFile.id.id = ?1 and location.id = ?2"))
                .thenReturn(mutationQuery);

        repository.unassignFromLocation(sclFileId, locationId);

        verify(mutationQuery).setParameter(1, sclFileId);
        verify(mutationQuery).setParameter(2, locationId);
        verify(mutationQuery).executeUpdate();
    }

    @Test
    void findBySclFileIdAndVersion_WhenCalled_ThenBindsVersionComponents() {
        var sclFileId = UUID.randomUUID();
        var version = "2.3.4";
        when(entityManager.createQuery(anyString(), eq(HistorizedSclFile.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        var result = repository.findBySclFileIdAndVersion(sclFileId, version);

        assertFalse(result.isPresent());
        verify(entityManager).createQuery(contains("sclFile.id.id = ?1"), eq(HistorizedSclFile.class));
        verify(entityManager).createQuery(contains("sclFile.id.majorVersion = ?2"), eq(HistorizedSclFile.class));
        verify(entityManager).createQuery(contains("sclFile.id.minorVersion = ?3"), eq(HistorizedSclFile.class));
        verify(entityManager).createQuery(contains("sclFile.id.patchVersion = ?4"), eq(HistorizedSclFile.class));
        verify(query).setParameter(1, sclFileId);
        verify(query).setParameter(2, 2);
        verify(query).setParameter(3, 3);
        verify(query).setParameter(4, 4);
        verify(query).setMaxResults(1);
    }

    @Test
    void searchLatest_WhenInvalidLocationIdProvided_ThenFailsBeforeQuery() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.searchLatest(null, null, "invalid", null, null, null));
        verifyNoInteractions(entityManager);
    }
}
