// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository.sqlite;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.sqlite.SQLiteDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.extension.ExtensionContext.Namespace.GLOBAL;

public class SQLiteServerJUnitExtension implements BeforeAllCallback, ExtensionContext.Store.CloseableResource, AutoCloseable {

    private static final Logger LOGGER = LogManager.getLogger(SQLiteServerJUnitExtension.class);
    private static SQLiteDataSource dataSource;

    private Path databaseFile;

    @Override
    public void beforeAll(final ExtensionContext context) throws IOException {
        synchronized (SQLiteServerJUnitExtension.class) {
            if (dataSource != null) {
                return;
            }

            // A file-backed database lets Flyway and Hibernate share independent connections.
            var targetDirectory = Files.createDirectories(Path.of("target"));
            databaseFile = Files.createTempFile(targetDirectory, "compas-scl-data-", ".db").toAbsolutePath();

            var sqlite = new SQLiteDataSource();
            sqlite.setUrl("jdbc:sqlite:" + databaseFile + "?foreign_keys=true");
            try {
                Flyway.configure()
                        .dataSource(sqlite)
                        .locations("classpath:org/lfenergy/compas/scl/data/repository/sqlite/db/migration")
                        .load()
                        .migrate();
            } catch (RuntimeException | Error exception) {
                try {
                    Files.deleteIfExists(databaseFile);
                } catch (IOException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
                throw exception;
            }

            context.getRoot().getStore(GLOBAL).put(SQLiteServerJUnitExtension.class, this);
            dataSource = sqlite;
        }
    }

    @Override
    public void close() {
        synchronized (SQLiteServerJUnitExtension.class) {
            try {
                Files.deleteIfExists(databaseFile);
            } catch (IOException exp) {
                LOGGER.error("Error closing the Embedded Database.", exp);
            } finally {
                dataSource = null;
            }
        }
    }

    public static synchronized DataSource getDataSource() {
        return dataSource;
    }

    public static String getDialect() {
        return "org.hibernate.community.dialect.SQLiteDialect";
    }
}
