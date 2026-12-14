-- SPDX-FileCopyrightText: 2026 BearingPoint GmbH
--
-- SPDX-License-Identifier: Apache-2.0

--
-- Creating table to hold plugins custom resources.
-- Since SQLite does not support UUID natively, use randomblobs and concatenation for the default UUIDv4 value.
--
create table plugins_custom_resource (
    id blob not null default (unhex(hex(randomblob(6)) || '4' || substr(hex(randomblob(2)), 2)
        || substr('89AB', (random() & 3) + 1, 1) || substr(hex(randomblob(8)), 2))),
    type varchar(255) not null,
    tenant varchar(255) not null default 'default',
    name varchar(255) not null,
    description text,
    content_type varchar(50) not null,
    content text not null,
    version varchar(50) not null,
    data_compatibility_version varchar(50) not null,
    uploaded_at timestamp not null default (cast(unixepoch('subsec') * 1000 as integer)),
    primary key (id)
);

create unique index plugins_custom_resource_unique_version on plugins_custom_resource(type, tenant, name, version);
create index plugins_custom_resource_type on plugins_custom_resource(type);
create index plugins_custom_resource_tenant on plugins_custom_resource(tenant);
create index plugins_custom_resource_uploaded_at on plugins_custom_resource(uploaded_at);
