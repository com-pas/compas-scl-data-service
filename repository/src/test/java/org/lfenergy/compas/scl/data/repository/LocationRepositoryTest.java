// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import org.hibernate.query.TypedParameterValue;
import org.hibernate.type.StandardBasicTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lfenergy.compas.scl.data.entities.Location;
import org.mockito.Mock;
import org.mockito.Answers;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationRepositoryTest {

    @Mock
    private EntityManager entityManager;

    @Mock(answer = Answers.RETURNS_SELF)
    private Query mutationQuery;

    @Mock(answer = Answers.RETURNS_SELF)
    private TypedQuery<Location> query;

    @Mock(answer = Answers.RETURNS_SELF)
    private TypedQuery<Long> countQuery;

    private LocationRepository repository;

    @BeforeEach
    void setUp() {
        repository = new LocationRepository(entityManager);
        lenient().when(entityManager.createQuery(anyString(), eq(Location.class))).thenReturn(query);
        lenient().when(entityManager.createQuery(anyString(), eq(Long.class))).thenReturn(countQuery);
    }

    // ---- hasDuplicateValues ------------------------------------------------

    @Test
    void hasDuplicateValues_WhenDuplicateExists_ThenReturnsTrue() {
        when(countQuery.getSingleResult()).thenReturn(1L);

        assertTrue(repository.hasDuplicateValues("K1", "N1"));
    }

    @Test
    void hasDuplicateValues_WhenNoDuplicate_ThenReturnsFalse() {
        when(countQuery.getSingleResult()).thenReturn(0L);

        assertFalse(repository.hasDuplicateValues("K1", "N1"));
    }

    @Test
    void hasDuplicateValues_WhenExactlyOneMatch_ThenReturnsTrue() {
        when(countQuery.getSingleResult()).thenReturn(1L);

        assertTrue(repository.hasDuplicateValues("any-key", "any-name"));
    }

    // ---- hasDuplicateValuesExcluding ----------------------------------------

    @Test
    void hasDuplicateValuesExcluding_WhenDuplicateExists_ThenReturnsTrue() {
        var id = UUID.randomUUID();
        when(countQuery.getSingleResult()).thenReturn(2L);

        assertTrue(repository.hasDuplicateValuesExcluding("K1", "N1", id));
    }

    @Test
    void hasDuplicateValuesExcluding_WhenNoDuplicate_ThenReturnsFalse() {
        var id = UUID.randomUUID();
        when(countQuery.getSingleResult()).thenReturn(0L);

        assertFalse(repository.hasDuplicateValuesExcluding("K1", "N1", id));
    }

    @Test
    void hasDuplicateValuesExcluding_WhenQueryContainsExcludeCondition_ThenQueryUsesIdCondition() {
        var id = UUID.randomUUID();
        when(countQuery.getSingleResult()).thenReturn(0L);

        repository.hasDuplicateValuesExcluding("K1", "N1", id);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(Long.class));
        assertEquals("select count(l) from Location l where (l.key = ?1 or l.name = ?2) and l.id <> ?3", captor.getValue());
        verify(countQuery).setParameter(1, "K1");
        verify(countQuery).setParameter(2, "N1");
        verify(countQuery).setParameter(3, id);
    }

    // ---- listPaged ---------------------------------------------------------

    @Test
    void listPaged_WhenCalled_ThenReturnsPagedLocations() {
        var loc1 = new Location();
        var loc2 = new Location();
        when(query.getResultList()).thenReturn(List.of(loc1, loc2));

        var result = repository.listPaged(0, 10);

        assertEquals(2, result.size());
        assertSame(loc1, result.get(0));
        assertSame(loc2, result.get(1));
        verify(query).setFirstResult(0);
        verify(query).setMaxResults(10);
    }

    @Test
    void listPaged_WhenCalled_ThenSortsByName() {
        when(query.getResultList()).thenReturn(List.of());

        repository.listPaged(0, 5);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(captor.capture(), eq(Location.class));
        assertEquals("from Location l order by l.name", captor.getValue());
        verify(query).setFirstResult(0);
        verify(query).setMaxResults(5);
    }

    @Test
    void listPaged_WhenSecondPage_ThenPassesCorrectPageParams() {
        when(query.getResultList()).thenReturn(List.of());

        repository.listPaged(2, 15);

        verify(query).setFirstResult(30);
        verify(query).setMaxResults(15);
    }

    // ---- countTotal --------------------------------------------------------

    @Test
    void countTotal_WhenCalled_ThenReturnsCountFromRepository() {
        when(countQuery.getSingleResult()).thenReturn(42L);

        assertEquals(42L, repository.countTotal());
    }

    @Test
    void countTotal_WhenEmpty_ThenReturnsZero() {
        when(countQuery.getSingleResult()).thenReturn(0L);

        assertEquals(0L, repository.countTotal());
    }

    // ---- recalculateAssignedResources --------------------------------------

    @Test
    void recalculateAssignedResources_WhenCalled_ThenExecutesNativeUpdate() {
        var locationId = UUID.randomUUID();
        when(entityManager.createNativeQuery(anyString())).thenReturn(mutationQuery);

        repository.recalculateAssignedResources(locationId);

        verify(entityManager).createNativeQuery(anyString());
        verify(mutationQuery).executeUpdate();
    }

    @Test
    void recalculateAssignedResources_WhenCalled_ThenQueryUpdatesLocationTable() {
        var locationId = UUID.randomUUID();
        when(entityManager.createNativeQuery(anyString())).thenReturn(mutationQuery);

        repository.recalculateAssignedResources(locationId);

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(captor.capture());
        var sql = captor.getValue();
        assertTrue(sql.contains("UPDATE location"), "SQL must update location table");
        assertTrue(sql.contains("assigned_resources"), "SQL must set assigned_resources");
        assertTrue(sql.contains("historized_scl_file"), "SQL must count from historized_scl_file");
    }

    @Test
    void recalculateAssignedResources_WhenCalled_ThenSetsLocationIdParameter() {
        var locationId = UUID.randomUUID();
        when(entityManager.createNativeQuery(anyString())).thenReturn(mutationQuery);

        repository.recalculateAssignedResources(locationId);

        // Named parameter :locationId is set once; Hibernate applies it to all occurrences
        verify(mutationQuery).setParameter(eq("locationId"), argThat(value ->
                value instanceof TypedParameterValue<?> typed
                        && typed.type().equals(StandardBasicTypes.UUID)
                        && typed.value().equals(locationId)));
    }

    @Test
    void findByIdOptional_WhenCalled_ThenHandlesPresentAndMissing() {
        var id = UUID.randomUUID();
        var location = new Location();
        when(entityManager.find(Location.class, id)).thenReturn(location).thenReturn(null);

        assertSame(location, repository.findByIdOptional(id).orElseThrow());
        assertTrue(repository.findByIdOptional(id).isEmpty());
    }

    @Test
    void listAll_WhenCalled_ThenUsesTypedQuery() {
        var location = new Location();
        when(query.getResultList()).thenReturn(List.of(location));

        assertSame(location, repository.listAll().get(0));
        verify(entityManager).createQuery("from Location", Location.class);
    }
}
