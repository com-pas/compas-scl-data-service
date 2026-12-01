-- SPDX-FileCopyrightText: 2026 BearingPoint GmbH
--
-- SPDX-License-Identifier: Apache-2.0

--
-- Creating table to hold SCL Data. The SCL is identified by its ID, but there can be multiple versions.
-- SQLite does not support UUID natively, so we use BLOB to store the UUID as a 16-byte value.
--
create table scl_file (
    id blob not null,
    major_version smallint not null,
    minor_version smallint not null,
    patch_version smallint not null,
    type varchar(3) not null,
    name varchar(255) not null,
    scl_data text not null,
    creation_date timestamp default (cast(unixepoch('subsec') * 1000 as integer)),
    created_by varchar(255) not null,
    is_deleted boolean default false,
    primary key (id, major_version, minor_version, patch_version)
);

create index scl_file_type on scl_file(type);
