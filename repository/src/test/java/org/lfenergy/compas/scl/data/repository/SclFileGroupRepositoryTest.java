// SPDX-FileCopyrightText: 2026 Alliander N.V.
//
// SPDX-License-Identifier: Apache-2.0

package org.lfenergy.compas.scl.data.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lfenergy.compas.scl.data.entities.SclFileGroup;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SclFileGroupRepositoryTest {
    @Mock
    private EntityManager entityManager;

    @Mock(answer = Answers.RETURNS_SELF)
    private TypedQuery<Long> countQuery;

    @Mock
    private TypedQuery<SclFileGroup> query;

    private SclFileGroupRepository repository;

    @BeforeEach
    void setUp() {
        repository = new SclFileGroupRepository(entityManager);
    }

    @Test
    void codeExists_WhenSclFileGroupExists_ThenReturnsTrue() {
        when(entityManager
                .createQuery("select count(g) from SclFileGroup g where code = ?1", Long.class))
                .thenReturn(countQuery);
        when(countQuery.getSingleResult()).thenReturn(1L);

        assertTrue(repository.doesCodeExist("SCD"));
        verify(countQuery).setParameter(1, "SCD");
    }

    @Test
    void listAll_WhenCalled_ThenReturnSorted() {
        var group1 = new SclFileGroup();
        group1.setName("ABC");
        var group2 = new SclFileGroup();
        group2.setName("XYZ");

        when(entityManager.createQuery("from SclFileGroup order by name", SclFileGroup.class)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(group1, group2));

        var result = repository.listAll();
        assertEquals(List.of(group1, group2), result);
    }

    @Test
    void codeExists_WhenMissing_ThenReturnsFalse() {
        when(entityManager.createQuery(anyString(), eq(Long.class))).thenReturn(countQuery);
        when(countQuery.getSingleResult()).thenReturn(0L);

        assertFalse(repository.doesCodeExist("missing"));
    }
}
