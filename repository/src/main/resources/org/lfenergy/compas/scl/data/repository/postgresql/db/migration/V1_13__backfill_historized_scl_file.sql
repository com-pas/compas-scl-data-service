-- SPDX-FileCopyrightText: 2026 BearingPoint GmbH
--
-- SPDX-License-Identifier: Apache-2.0

--
-- Backfill history entries for SCL files that are missing in the historized_scl_file table.
-- Values are calculated in the following way:
--  location_id: taken from the most recent historized_scl_file entry for this SCL file, if any
--               otherwise null
--     scl_file: taken from the SCL file (id, major_version, minor_version, patch_version)
-- content_type: application/xml
--     filename: taken from the SCL file if specified in the Private/SclName element
--               otherwise constructed as name.type.xml
--      comment: taken from the SCL file if "what" is specified in the Header/Hitem element with matching version
--               otherwise null
--   changed_at: taken from the SCL file if "when" is specified in the Header/Hitem element with matching version
--               and has the expected format, otherwise taken from the SCL file creation_date
--               use now() if that is also null (should never happen)
--     archived: default (false)
--    available: default (true)
--

-- temporary helper: convert the "when" value to a timestamp, returns null instead of failing on invalid values
create function backfill_try_cast_hitem_when(value text) returns timestamp with time zone
    language plpgsql
as $$
begin
    -- check for null or format not matching expected 'yyyy-MM-dd'T'HH:mm:ssXXX', return null in that case
    if value is null or value !~ '^\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\d|3[01])T([01]\d|2[0-3]):[0-5]\d:[0-5]\d(Z|[+-]([01]\d|2[0-3]):[0-5]\d)$' then
        return null;
    end if;
    return value::timestamp with time zone;
exception
    when others then
        return null;
end;
$$;

-- get missing versions of files that are not yet in the historized_scl_file table based on the id and version numbers
with missing_versions as (
    select f.id, f.major_version, f.minor_version, f.patch_version,
           f.name, f.type, f.creation_date, xmlparse(document f.scl_data) as document
      from scl_file f
     where f.is_deleted = false
       and xml_is_well_formed_document(f.scl_data)
       and not exists (
         select 1
           from historized_scl_file h
          where (h.scl_file_id, h.scl_file_major_version, h.scl_file_minor_version, h.scl_file_patch_version)
                   = (f.id, f.major_version, f.minor_version, f.patch_version)
     )
)
insert into historized_scl_file (
    location_id, scl_file_id, scl_file_major_version, scl_file_minor_version, scl_file_patch_version,
    content_type, filename, comment, changed_at
)
select (
           -- get the location_id from the most recent historized_scl_file entry for this SCL file, if any
           select h.location_id
             from historized_scl_file h
            where h.scl_file_id = f.id
            order by h.scl_file_major_version desc, h.scl_file_minor_version desc, h.scl_file_patch_version desc,
                     h.changed_at desc, h.id desc
            limit 1
       ),
       f.id, f.major_version, f.minor_version, f.patch_version,
       'application/xml',
       left(coalesce(nullif(btrim(scl.filename, E' \t\n\r'), ''), f.name || '.' || f.type || '.xml'), 255),
       left(history.comment, 255),
       coalesce(backfill_try_cast_hitem_when(btrim(history.changed_at, E' \t\n\r')),
                f.creation_date::timestamp with time zone, now())
  from missing_versions f
  -- extract filename from the SCL file if specified
  left join lateral xmltable(
      xmlnamespaces('http://www.iec.ch/61850/2003/SCL' as scl,
                    'https://www.lfenergy.org/compas/extension/v1' as compas),
      '/scl:SCL' passing f.document
      columns filename text path 'scl:Private[@type="compas_scl"][1]/compas:SclName[1]'
  ) scl on true
  -- extract comment (what) and changed_at (when) from the matching Hitem in the SCL file if specified
  left join lateral xmltable(
      xmlnamespaces('http://www.iec.ch/61850/2003/SCL' as scl),
      format('(/scl:SCL/scl:Header//scl:Hitem[(not(@revision) or @revision="") and @version="%s.%s.%s"])[1]',
             f.major_version, f.minor_version, f.patch_version) passing f.document
      columns    comment text path '@what',
              changed_at text path '@when'
  ) history on true;

drop function backfill_try_cast_hitem_when(text);
