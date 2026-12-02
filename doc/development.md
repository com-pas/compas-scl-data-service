<!--
SPDX-FileCopyrightText: 2025 BearingPoint GmbH

SPDX-License-Identifier: Apache-2.0
-->

# Development

## Database selection

You can select the database the application should run with by using different Quarkus profiles. The following profiles
are available for local development:

- `local` (port 8080): uses a PostgreSQL database that is automatically started by Quarkus Dev Services
- `dev-postgresql` (port 9092): uses a PostgreSQL database that you have to provide, for example via Docker Compose in
  `src/test/resources/docker-compose.yml`
- `dev-sqlite` (port 9092): uses a SQLite database that is automatically created by the application (either in-memory or in a file)

For more information and configuration options for the database implementations go to [Database](./database.md).

## Using Quarkus-provided PostgreSQL database (local)

Run the application with Quarkus-provided PostgreSQL database in development mode:
```bash
  cd src/test/resources/docker-compose.yml
  docker-compose up keycloak

  mvn -DskipTests=true -Dquarkus.profile=local package io.quarkus:quarkus-maven-plugin::dev
```

In case of issues enable full debug logging by uncommenting the enable `ALL` logs in the corresponding
`src/main/resources/application-*.properties` file:
```properties
    quarkus.log.level = ALL
    quarkus.log.category."org.lfenergy.compas.scl.data".level = ALL
```

## Verifying setup

To verify that the setup is correct, you can use the following curl command to list all ICDs in the database:
```
    curl -X GET "http://localhost:8080/compas-scl-data-service/scl/v1/ICD/list" -H "Accept: application/xml"
```

If authentication is enabled, you will also need to provide a token via `-H "Authorization: Bearer <ACCESS_TOKEN>"`.
The `<ACCESS_TOKEN>` should be replaced with a valid JWT token obtained from Keycloak with following command:
```bash
    curl -X POST "http://localhost:8089/auth/realms/compas/protocol/openid-connect/token" \
    -H "Content-Type: application/x-www-form-urlencoded" \
    -d "client_id=scl-data-service&username=scl-data-editor&password=editor&grant_type=password"
```

## Connecting to local PostgreSQL database (dev-postgresql)

To connect to the local PostgreSQL database, in addition to starting keycloak, you also need to start the PostgreSQL
service using Docker Compose:
```
    cd app/src/test/resources/docker-compose.yml
    docker-compose up keycloak postgresql
```

Then start the application in development mode with the dev-postgresql profile:
```bash
    mvn -DskipTests=true -Dquarkus.profile=dev-postgresql package io.quarkus:quarkus-maven-plugin::dev
```

You can then verify the setup described above by using the same curl commands as mentioned earlier.

## Using SQLite database (dev-sqlite)

Similar to the local profile, start keycloak and then start the application in development mode with the dev-sqlite profile:
```bash
    mvn -DskipTests=true -Dquarkus.profile=dev-sqlite package io.quarkus:quarkus-maven-plugin::dev
```

Then again, verify the setup by using the curl commands mentioned earlier. By default, the SQLite database will be
in-memory, but you can also specify a file path for the database by setting the `SQLITE_FILE` environment variable
before starting the application.
