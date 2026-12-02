-- SPDX-FileCopyrightText: 2026 BearingPoint GmbH
--
-- SPDX-License-Identifier: Apache-2.0

--
-- Creating table to hold archived resources. The archived resource is identified by its ID.
--
create table archived_resource (
    id blob not null primary key,
    resource_id blob,
    name varchar(255) not null,
    version varchar(50) not null,
    location_id varchar(255),
    location varchar(255),
    note text,
    author varchar(255) not null,
    approver varchar(255),
    type varchar(50) not null,
    content_type varchar(50) not null,
    voltage varchar(50),
    modified_at timestamp not null,
    archived_at timestamp not null,
    archiving_comment text
);

create index idx_archived_resource_resource_id on archived_resource(resource_id);
create index idx_archived_resource_archived_at on archived_resource(archived_at);

create table archived_resource_tag (
    archived_resource_id blob not null,
    tag_key varchar(255) not null,
    tag_value varchar(255) not null
);

create index idx_archived_resource_tag_resource_id on archived_resource_tag(archived_resource_id);
