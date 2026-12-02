// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lfenergy.compas.scl.data.entities.ArchivedResource;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArchivedResourceRepositoryTest {

    @Mock
    private EntityManager entityManager;

    @Mock(answer = Answers.RETURNS_SELF)
    private TypedQuery<ArchivedResource> query;

    @Mock(answer = Answers.RETURNS_SELF)
    private TypedQuery<Long> countQuery;

    private ArchivedResourceRepository repository;

    @BeforeEach
    void setUp() {
        repository = new ArchivedResourceRepository(entityManager);
        lenient().when(entityManager.createQuery(anyString(), eq(ArchivedResource.class))).thenReturn(query);
        lenient().when(entityManager.createQuery(anyString(), eq(Long.class))).thenReturn(countQuery);
    }

    // ---- findAllByResourceId -----------------------------------------------

    @Test
    void findAllByResourceId_WhenCalled_ThenDelegatesToListWithQuery() {
        var resourceId = UUID.randomUUID();
        var e1 = new ArchivedResource();
        var e2 = new ArchivedResource();
        when(query.getResultList()).thenReturn(List.of(e1, e2));

        var result = repository.findAllByResourceId(resourceId);

        assertEquals(List.of(e1, e2), result);
    }

    @Test
    void findAllByResourceId_WhenNoEntries_ThenReturnsEmptyList() {
        var resourceId = UUID.randomUUID();
        when(query.getResultList()).thenReturn(List.of());

        var result = repository.findAllByResourceId(resourceId);

        assertTrue(result.isEmpty());
    }

    @Test
    void findAllByResourceId_WhenCalled_ThenQueryOrdersByArchivedAtDesc() {
        var resourceId = UUID.randomUUID();
        when(query.getResultList()).thenReturn(List.of());

        repository.findAllByResourceId(resourceId);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(ArchivedResource.class));
        assertTrue(captor.getValue().contains("archivedAt desc"),
                "Query must order by archivedAt desc");
    }

    // ---- findLatestByResourceId --------------------------------------------

    @Test
    void findLatestByResourceId_WhenEntryExists_ThenReturnsOptionalPresent() {
        var resourceId = UUID.randomUUID();
        var entity = new ArchivedResource();

        when(query.getResultList()).thenReturn(List.of(entity));

        var result = repository.findLatestByResourceId(resourceId);

        assertTrue(result.isPresent());
        assertSame(entity, result.get());
    }

    @Test
    void findLatestByResourceId_WhenNoEntry_ThenReturnsEmptyOptional() {
        var resourceId = UUID.randomUUID();

        when(query.getResultList()).thenReturn(List.of());

        var result = repository.findLatestByResourceId(resourceId);

        assertFalse(result.isPresent());
    }

    // ---- existsByResourceIdAndVersion --------------------------------------

    @Test
    void existsByResourceIdAndVersion_WhenEntryExists_ThenReturnsTrue() {
        var resourceId = UUID.randomUUID();
        when(countQuery.getSingleResult()).thenReturn(1L);

        assertTrue(repository.existsByResourceIdAndVersion(resourceId, "1.0.0"));
    }

    @Test
    void existsByResourceIdAndVersion_WhenEntryDoesNotExist_ThenReturnsFalse() {
        var resourceId = UUID.randomUUID();
        when(countQuery.getSingleResult()).thenReturn(0L);

        assertFalse(repository.existsByResourceIdAndVersion(resourceId, "1.0.0"));
    }

    @Test
    void existsByResourceIdAndVersion_WhenCalled_ThenQueryChecksResourceIdAndVersion() {
        var resourceId = UUID.randomUUID();
        when(countQuery.getSingleResult()).thenReturn(0L);

        repository.existsByResourceIdAndVersion(resourceId, "2.0.0");

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(Long.class));
        assertTrue(captor.getValue().contains("resourceId = ?1"),
                "Query must filter on resourceId");
        assertTrue(captor.getValue().contains("version = ?2"),
                "Query must filter on version");
    }

    // ---- searchByFilters — no filters → listAll() -------------------------

    @Test
    void searchByFilters_WhenNoFiltersProvided_ThenCallsListAll() {
        var e1 = new ArchivedResource();
        when(query.getResultList()).thenReturn(List.of(e1));

        var result = repository.searchByFilters(null, null, null, null, null, null, null, null);

        assertSame(e1, result.get(0));
        verify(entityManager).createQuery("from ArchivedResource", ArchivedResource.class);
    }

    @Test
    void searchByFilters_WhenAllFiltersBlank_ThenCallsListAll() {
        when(query.getResultList()).thenReturn(List.of());

        repository.searchByFilters("", " ", "", "", "", "", null, null);

        verify(entityManager).createQuery("from ArchivedResource", ArchivedResource.class);
    }

    // ---- searchByFilters — exact filters ----------------------------------

    @Test
    void searchByFilters_WhenLocationProvided_ThenListContainsLocationCondition() {
        when(query.getResultList()).thenReturn(List.of());

        repository.searchByFilters("LOC-01", null, null, null, null, null, null, null);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(ArchivedResource.class));
        assertTrue(captor.getValue().contains("location = :location"));
        verify(query).setParameter("location", "LOC-01");
    }

    @Test
    void searchByFilters_WhenTypeProvided_ThenListContainsTypeCondition() {
        when(query.getResultList()).thenReturn(List.of());

        repository.searchByFilters(null, null, null, null, "SCD", null, null, null);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(ArchivedResource.class));
        assertTrue(captor.getValue().contains("type = :type"));
        verify(query).setParameter("type", "SCD");
    }

    @Test
    void searchByFilters_WhenNameProvided_ThenQueryUsesLikeOnLower() {
        when(query.getResultList()).thenReturn(List.of());

        repository.searchByFilters(null, "Test", null, null, null, null, null, null);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(ArchivedResource.class));
        assertTrue(captor.getValue().contains("lower(name) like :name"));
        verify(query).setParameter("name", "%test%");
    }

    @Test
    void searchByFilters_WhenApproverProvided_ThenQueryUsesLikeOnLower() {
        when(query.getResultList()).thenReturn(List.of());

        repository.searchByFilters(null, null, "Alice", null, null, null, null, null);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(ArchivedResource.class));
        assertTrue(captor.getValue().contains("lower(approver) like :approver"));
        verify(query).setParameter("approver", "%alice%");
    }

    @Test
    void searchByFilters_WhenFromProvided_ThenQueryContainsFromCondition() {
        var from = OffsetDateTime.now().minusDays(7);
        when(query.getResultList()).thenReturn(List.of());

        repository.searchByFilters(null, null, null, null, null, null, from, null);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(ArchivedResource.class));
        assertTrue(captor.getValue().contains("archivedAt >= :from"));
        verify(query).setParameter("from", from);
    }

    @Test
    void searchByFilters_WhenToProvided_ThenQueryContainsToCondition() {
        var to = OffsetDateTime.now();
        when(query.getResultList()).thenReturn(List.of());

        repository.searchByFilters(null, null, null, null, null, null, null, to);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(ArchivedResource.class));
        assertTrue(captor.getValue().contains("archivedAt <= :to"));
        verify(query).setParameter("to", to);
    }

    @Test
    void searchByFilters_WhenMultipleFilters_ThenConditionsJoinedWithAnd() {
        when(query.getResultList()).thenReturn(List.of());

        repository.searchByFilters("LOC", null, null, null, "SCD", null, null, null);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(ArchivedResource.class));
        assertTrue(captor.getValue().contains(" and "),
                "Multiple conditions must be joined with 'and'");
    }

    @Test
    void searchByFilters_WhenVoltageProvided_ThenListContainsVoltageCondition() {
        when(query.getResultList()).thenReturn(List.of());

        repository.searchByFilters(null, null, null, null, null, "110kV", null, null);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(ArchivedResource.class));
        assertTrue(captor.getValue().contains("voltage = :voltage"));
        verify(query).setParameter("voltage", "110kV");
    }

    @Test
    void searchByFilters_WhenContentTypeProvided_ThenListContainsContentTypeCondition() {
        when(query.getResultList()).thenReturn(List.of());

        repository.searchByFilters(null, null, null, "application/xml", null, null, null, null);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(ArchivedResource.class));
        assertTrue(captor.getValue().contains("contentType = :contentType"));
        verify(query).setParameter("contentType", "application/xml");
    }
}
