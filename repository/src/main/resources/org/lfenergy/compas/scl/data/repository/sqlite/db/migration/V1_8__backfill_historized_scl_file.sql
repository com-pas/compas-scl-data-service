-- SPDX-FileCopyrightText: 2026 BearingPoint GmbH
--
-- SPDX-License-Identifier: Apache-2.0

--
-- Insert history entry for LNode library into historized_scl_file table
--
insert into historized_scl_file (
    scl_file_id, scl_file_major_version, scl_file_minor_version, scl_file_patch_version,
    content_type, filename, comment, changed_at
)
select id, major_version, minor_version, patch_version,
       'application/xml', name, 'SCL created', unixepoch('2025-07-14T12:31:58Z') * 1000
  from scl_file
 where id = X'fc55c46dc1094ccdbf669f1d0e135689'
   and major_version = 1
   and minor_version = 0
   and patch_version = 0;
