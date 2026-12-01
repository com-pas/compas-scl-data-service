-- SPDX-FileCopyrightText: 2026 BearingPoint GmbH
--
-- SPDX-License-Identifier: Apache-2.0

--
-- Creating table to hold Location data. A Location is identified by its UUID.
--
create table location (
    id blob not null default (unhex(hex(randomblob(6)) || '4' || substr(hex(randomblob(2)), 2)
        || substr('89AB', (random() & 3) + 1, 1) || substr(hex(randomblob(8)), 2))),
    key varchar(255) not null,
    name varchar(255) not null,
    description text,
    assigned_resources int not null default 0,
    primary key (id)
);

create unique index location_unique_key  on location(key);
create unique index location_unique_name on location(name);
