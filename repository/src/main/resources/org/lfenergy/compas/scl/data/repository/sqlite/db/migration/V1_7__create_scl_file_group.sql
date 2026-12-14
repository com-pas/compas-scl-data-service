-- SPDX-FileCopyrightText: 2026 BearingPoint GmbH
--
-- SPDX-License-Identifier: Apache-2.0

--
-- Creating table to hold the SCL file groups. A group is identified by its ID.
--
create table scl_file_group (
    id blob not null default (unhex(hex(randomblob(6)) || '4' || substr(hex(randomblob(2)), 2)
        || substr('89AB', (random() & 3) + 1, 1) || substr(hex(randomblob(8)), 2))),
    code varchar(3) not null unique,
    name varchar(50) not null,
    description varchar(255),

    primary key (id)
);

insert into scl_file_group(code, name, description) values
  ('CID', 'CID', 'Configured IED Description'),
  ('ICD', 'ICD', 'IED Capability Description'),
  ('IID', 'IID', 'IED Instance Description'),
  ('ISD', 'ISD', 'IED Specification Description'),
  ('SCD', 'SCD', 'Substation Configuration Description'),
  ('SSD', 'SSD', 'Substation Specification Description'),
  ('SED', 'SED', 'System Exchange Description'),
  ('STD', 'STD', 'System Template Definition'),
  ('LNT', 'LNodeTypeLibrary', 'LNode Type Library'),
  ('BAY', 'BayTypical', 'Bay Typical');
