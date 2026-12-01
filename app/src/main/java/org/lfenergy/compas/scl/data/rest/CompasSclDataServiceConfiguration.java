// SPDX-FileCopyrightText: 2021 Alliander N.V.
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.rest;

import io.quarkus.arc.InjectableInstance;
import io.quarkus.arc.properties.IfBuildProperty;
import io.quarkus.runtime.Startup;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.lfenergy.compas.core.commons.ElementConverter;
import org.lfenergy.compas.scl.data.rest.api.plugins.resources.DataEntry;
import org.lfenergy.compas.scl.data.rest.api.plugins.resources.DataEntryWithContent;
import org.lfenergy.compas.scl.data.rest.api.plugins.resources.Error;
import org.lfenergy.compas.scl.data.rest.api.plugins.resources.PagedDataEntryResponse;
import org.lfenergy.compas.scl.data.rest.api.plugins.resources.UploadDataResponse;
import org.lfenergy.compas.scl.data.util.SclDataModelMarshaller;

/**
 * Create Beans from other dependencies that are used in the application.
 */
@RegisterForReflection(targets = {
        org.lfenergy.compas.core.commons.model.ErrorResponse.class,
        org.lfenergy.compas.core.commons.model.ErrorMessage.class,
        DataEntry.class,
        DataEntryWithContent.class,
        PagedDataEntryResponse.class,
        UploadDataResponse.class,
        Error.class
})
public class CompasSclDataServiceConfiguration {
    @Produces
    @ApplicationScoped
    public ElementConverter createElementConverter() {
        return new ElementConverter();
    }

    @Produces
    @ApplicationScoped
    public SclDataModelMarshaller createSclDataModelMarshaller() {
        return new SclDataModelMarshaller();
    }

    @Startup
    @Produces
    @ApplicationScoped
    @IfBuildProperty(name = "quarkus.datasource.active", stringValue = "false")
    EntityManager activeEntityManager(@Any InjectableInstance<Session> sessions) {
        return sessions.getActive();
    }
}
