-- SPDX-FileCopyrightText: 2026 BearingPoint GmbH
--
-- SPDX-License-Identifier: Apache-2.0

--
-- Creating table to hold history data of an SCL file. A history entry is identified by its UUID.
-- The history entry is linked to an SCL file and a location.
--
create table historized_scl_file (
    id blob not null default (unhex(hex(randomblob(6)) || '4' || substr(hex(randomblob(2)), 2)
        || substr('89AB', (random() & 3) + 1, 1) || substr(hex(randomblob(8)), 2))),
    location_id blob,
    scl_file_id blob not null,
    scl_file_major_version smallint not null,
    scl_file_minor_version smallint not null,
    scl_file_patch_version smallint not null,
    content_type varchar(255) not null,
    filename varchar(255) not null,
    comment varchar(255),
    changed_at timestamp with time zone not null default (cast(unixepoch('subsec') * 1000 as integer)),
    archived boolean not null default false,
    available boolean not null default true,

    primary key (id),

    constraint fk_historized_scl_file_location
        foreign key (location_id)
        references location (id)
        on delete set null,

    constraint fk_historized_scl_file_scl_file
        foreign key (scl_file_id, scl_file_major_version, scl_file_minor_version, scl_file_patch_version)
        references scl_file (id, major_version, minor_version, patch_version)
        on update cascade
        on delete cascade
);

create index idx_historized_scl_file_location_id on historized_scl_file (location_id);
create index idx_historized_scl_file_scl_file_id on historized_scl_file (scl_file_id);
