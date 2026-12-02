<!--
SPDX-FileCopyrightText: 2021 Alliander N.V.

SPDX-License-Identifier: Apache-2.0
-->

# Database Implementations

The common build includes JDBC drivers, named datasources, named Hibernate persistence units and migration sets for
both PostgreSQL and SQLite. The database kind that should be used can be specified at runtime using Quarkus profiles.
No separate Maven build or backend-specific output directory is needed. The repositories are shared by both
implementations and use JPA and the active `EntityManager` to access the database.

## PostgreSQL Implementation

PostgreSQL is the default runtime backend of the application. It is used in production by the default `prod`
profile. For development, use the `dev-postgresql` or `local` profiles.

### PostgreSQL Environment variables

Below environment variable(s) can be used to configure the connection to PostgreSQL, if PostgreSQL Server is used.

| Environment variable             | Java Property               | Description                                   | Example          |
| -------------------------------- | ------------------------------------------ | --------------------------------------------- | ---------------- |
| POSTGRESQL_HOST                  | -                           | Name of the Host where PostgreSQL runs.       | localhost        |
| POSTGRESQL_PORT                  | -                           | Port on the Host on which PostgreSQL runs.    | 5432             |
| POSTGRESQL_DB                    | -                           | The database used in PostgreSQL               | compas           |
| POSTGRESQL_USERNAME              | `quarkus.datasource."postgresql".username` | Username under which the application logs in. | postgres         |
| POSTGRESQL_PASSWORD              | `quarkus.datasource."postgresql".password` | Password of the username used above.          | postgres         |

The variables POSTGRESQL_HOST, POSTGRESQL_PORT and POSTGRESQL_DB are used to create the JDBC URL of the "postgresql"
datasource in the property file. The value is build like 'jdbc:postgresql://${POSTGRESQL_HOST}:${POSTGRESQL_PORT}/${POSTGRESQL_DB}'.
The variables have respectively the following defaults: 'localhost', '5432' and 'compas'.

## SQLite Implementation

SQLite is an alternative runtime backend that uses the same packaged artifact as PostgreSQL.
Enable it in production with `QUARKUS_PROFILE=prod,sqlite`, or use the `dev-sqlite` profile for development.
No backend-specific Maven profile or clean rebuild is needed to switch at startup. It is also possible to set the
following flags manually instead of using the Quarkus profile:
- `QUARKUS_DATASOURCE__POSTGRESQL__ACTIVE=false` (`quarkus.datasource."postgresql".active`)
- `QUARKUS_HIBERNATE_ORM__POSTGRESQL__ACTIVE=false` (`quarkus.hibernate-orm."postgresql".active`)
- `QUARKUS_FLYWAY__POSTGRESQL__ACTIVE=false` (`quarkus.flyway."postgresql".active`)
- `QUARKUS_DATASOURCE__SQLITE__ACTIVE=true` (`quarkus.datasource."sqlite".active`)
- `QUARKUS_HIBERNATE_ORM__SQLITE__ACTIVE=true` (`quarkus.hibernate-orm."sqlite".active`)
- `QUARKUS_FLYWAY__SQLITE__ACTIVE=true` (`quarkus.flyway."sqlite".active`)

### SQLite Environment variables

The following environment variables configure the SQLite connection in production and the `dev-sqlite` profile.

| Environment variable | Java Property | Description                                                       | Example           |
| -------------------- | ------------- | ----------------------------------------------------------------- | ----------------- |
| SQLITE_FILE          | -             | Path to the SQLite database file, or `:memory:` for in-memory use. | /data/compas.db   |
| SQLITE_ARGS          | -             | JDBC URL parameters for SQLite.                                   | foreign_keys=true |

The variables SQLITE_FILE and SQLITE_ARGS create the JDBC URL of the "sqlite" datasource in the property file.
The value is build like `jdbc:sqlite:${SQLITE_FILE}?${SQLITE_ARGS}`. The variables have respectively the following
defaults: ':memory:' and 'foreign_keys=true'. Set SQLITE_FILE to a file path to persist data across application restarts.
Note that the application needs write permissions to the directory containing the SQLite database file. For example,
if you run the application via the native image, use `chmod` before mounting the directory that should hold the SQLite
database file.

## Soft-Delete Feature

Both PostgreSQL and SQLite can be used in soft-delete mode. Set
`SCL_DATA_SERVICE_SOFT_DELETE_ENABLED=true` (`compas.scl-data-service.features.soft-delete-enabled`)
to mark SCL rows as deleted instead of physically deleting them. The production default is `false` while
development profiles have soft-delete enabled.

## Database Model

For the SCL Data Service the following table is automatically created using FlyWay. Database migration scripts are
available for both PostgreSQL and SQLite and are located in `repository/src/main/resources/org/lfenergy/compas/scl/data/repository`.

Table: scl_file

| Column        | Type         | Required | Description                                                        |
|---------------|--------------|----------|--------------------------------------------------------------------|
| id            | uuid         | True     | Unique ID generated according to standards                         |
| major_version | smallint     | True     | Versioning according to [Semantic Versioning](https://semver.org/) |
| minor_version | smallint     | True     | Versioning according to [Semantic Versioning](https://semver.org/) |
| patch_version | smallint     | True     | Versioning according to [Semantic Versioning](https://semver.org/) |
| type          | varchar(3)   | True     | The type of SCL stored                                             |
| name          | varchar(255) | True     | The name of the SCL File                                           |
| scl_data      | text         | True     | The SCL XML Content                                                |
| is_deleted    | boolean      | False    | Flag indicating whether the record is marked as deleted            |

## Development

### Building the application

You can use Maven to build the application and see if all tests are working using:

```shell script
./mvnw clean verify
```

Tests annotated with `@QuarkusTest` and `@QuarkusIntegrationTest` are tested using both PostgreSQL and SQLite.
This should normally be enough to also run the application, but there were cases that we need to build using:

```shell script
./mvnw clean install
```

This makes the local modules available for the app module to run the application.

### Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw -DskipTests=true -Dquarkus.profile=dev-postgresql package io.quarkus:quarkus-maven-plugin::dev
```

#### Application depends on a running PostgreSQL instance

Check [PostgreSQL on DockerHub](https://hub.docker.com/_/postgres?tab=description) for a running PostgreSQL docker
container. Use the following command to start the docker container.

```shell
docker run --rm --name compas_postgresql \
   -e POSTGRES_PASSWORD=postgres \
   -e POSTGRES_DB=compas \
   -e PGDATA=/var/lib/postgresql/data/compas \
   -v <LOCAL-DATA-DIR>:/var/lib/postgresql/data \
   -p 5432:5432 \
   -d postgres:latest
```

> **Note:** Replace <LOCAL-DATA-DIR> with a directory on your local machine, for instance "~/postgres".
> All data will be stored in this directory under "compas". This way data isn't lost after stopping the docker
> container.

#### Application depends on a running KeyCloak instance

Beside a PostgreSQL Database there is also a KeyCloak instance need to be running on port 8089 by default.
See [README.md](../README.md#security) for default values, if custom keycloak is used.

There is a preconfigured keycloak instance available in
the [CoMPAS Deployment Repository](https://github.com/com-pas/compas-deployment). This repository can be cloned and
when going to this directory the following command can be executed to create a local Docker Image with configuration.

```shell
cd <CoMPAS Deployment Repository Directory>/compas/keycloak
docker build -t compas_keycloak . 
```

There is now a Docker Image `compas_keycloak` created that can be started using the following command

```shell
docker run --rm --name compas_keycloak \
   -p 8089:8080 
   -d compas_keycloak:latest
```

### Creating a Docker image with native executable

The releases created in the repository will create a docker image with a native executable. If you're running a Linux
system it's possible to create and run the executable locally. You can create a Docker image with native executable
using:

```shell script
./mvnw package -Pnative-image
```

You can then execute your native executable with: `./app/target/app-{VERSION}-runner`

### Creating a Docker image with JVM executable

There is also a profile to create a Docker Image which runs the application using a JVM. You can create a Docker Image
with JVM executable using:

```shell script
./mvnw package -Pjvm-image
```

The JVM Image can also (temporary) be created by the release action if there are problems creating or running the
native executable.
