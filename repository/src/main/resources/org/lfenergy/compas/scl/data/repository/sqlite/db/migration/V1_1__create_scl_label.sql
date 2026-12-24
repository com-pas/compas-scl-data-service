-- SPDX-FileCopyrightText: 2026 BearingPoint GmbH
--
-- SPDX-License-Identifier: Apache-2.0

--
-- Creating table to hold SCL Labels. Labels should be unique, because they are part of the PK.
--
create table scl_label (
    scl_id blob not null,
    major_version smallint not null,
    minor_version smallint not null,
    patch_version smallint not null,
    label_value varchar(255) not null,
    primary key (scl_id, major_version, minor_version, patch_version, label_value),
    constraint fk_label_to_scl
        foreign key (scl_id, major_version, minor_version, patch_version)
        references scl_file (id, major_version, minor_version, patch_version)
        on delete cascade
);
