// SPDX-FileCopyrightText: 2021 Alliander N.V.
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.rest;

import io.quarkus.arc.InjectableInstance;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class CompasSclDataServiceConfigurationTest {
    @Test
    void createElementConverter_WhenCalled_ThenObjectReturned() {
        assertNotNull(new CompasSclDataServiceConfiguration().createElementConverter());
    }

    @Test
    void createSclDataModelMarshaller_WhenCalled_ThenObjectReturned() {
        assertNotNull(new CompasSclDataServiceConfiguration().createSclDataModelMarshaller());
    }

    @Test
    @SuppressWarnings("unchecked")
    void entityManagerProducerUsesOnlyActiveSession() {
        var sessions = (InjectableInstance<Session>) mock(InjectableInstance.class);
        var session = mock(Session.class);
        when(sessions.getActive()).thenReturn(session);

        assertSame(session, new CompasSclDataServiceConfiguration().activeEntityManager(sessions));
        verify(sessions, times(1)).getActive();
        verifyNoMoreInteractions(sessions);
    }
}
