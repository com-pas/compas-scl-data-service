// SPDX-FileCopyrightText: 2021 Alliander N.V.
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Tuple;
import jakarta.transaction.Transactional;
import org.lfenergy.compas.scl.data.entities.HistorizedSclFile;
import org.lfenergy.compas.scl.data.entities.SclFile;
import org.lfenergy.compas.scl.data.entities.SclFileId;
import org.lfenergy.compas.scl.data.exception.CompasNoDataFoundException;
import org.lfenergy.compas.scl.data.exception.CompasSclDataServiceException;
import org.lfenergy.compas.scl.data.model.HistoryItem;
import org.lfenergy.compas.scl.data.model.IAbstractItem;
import org.lfenergy.compas.scl.data.model.IHistoryItem;
import org.lfenergy.compas.scl.data.model.IItem;
import org.lfenergy.compas.scl.data.model.Item;
import org.lfenergy.compas.scl.data.model.SclMetaInfo;
import org.lfenergy.compas.scl.data.model.Version;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static jakarta.transaction.Transactional.TxType.REQUIRED;
import static jakarta.transaction.Transactional.TxType.SUPPORTS;
import static org.lfenergy.compas.scl.data.exception.CompasSclDataServiceErrorCode.*;

/**
 * Repository class that will be used to handle SCL File for a specific type of storage.
 * The repository class needs to be able to create and delete entries and find/list entries.
 */
public class CompasSclDataRepository {

    private final EntityManager entityManager;

    public CompasSclDataRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * List the latest version of all SCL Entries for a type of SCL.
     *
     * @param type The type of SCL to search for.
     * @return The list of entries found for the passed type.
     */
    @Transactional(SUPPORTS)
    public List<IItem> list(String type) {
        var hql = """
                select f
                  from SclFile f
                left join fetch f.labels
                 where f.type = :type
                   and f.isDeleted = false
                   and not exists (
                     select 1
                       from SclFile newer
                      where newer.id.id = f.id.id
                        and newer.type = f.type
                        and newer.isDeleted = false
                        and (newer.id.majorVersion, newer.id.minorVersion, newer.id.patchVersion)
                              > (f.id.majorVersion, f.id.minorVersion, f.id.patchVersion)
                   )
                order by f.name, f.id.majorVersion, f.id.minorVersion, f.id.patchVersion, f.id.id
                """;

        try {
            var files = entityManager.createQuery(hql, SclFile.class)
                    .setParameter("type", type)
                    .getResultList();

            var items = new ArrayList<IItem>(files.size());
            for (var file : files) {
                var key = file.getId();
                var labels = file.getLabels().stream().sorted().toList();
                items.add(new Item(key.getId().toString(), file.getName(), key.version(), labels));
            }
            return items;
        } catch (PersistenceException exp) {
            throw new CompasSclDataServiceException(DATABASE_SELECT_ERROR_CODE,
                    "Error listing scl entries from database!", exp);
        }
    }

    /**
     * List all versions for a specific SCL Entry for a type of SCL.
     *
     * @param type The type of SCL to search for the specific SCL.
     * @param id   The ID of the SCL to search for.
     * @return The list of versions found for that specific SCl Entry.
     */
    @Transactional(SUPPORTS)
    public List<IHistoryItem> listVersionsByUUID(String type, UUID id) {
        var hql = """
                select f.id as versionId, f.name as name, f.createdBy as author,
                       f.creationDate as creationDate, h.changedAt as changedAt, coalesce(h.comment, '') as what
                  from SclFile f
                left join HistorizedSclFile h on h.sclFile.id = f.id
                 where f.id.id = :id
                   and f.type = :type
                   and f.isDeleted = false
                   and not exists (
                     select 1
                       from HistorizedSclFile newer
                      where newer.sclFile.id = f.id
                        and (newer.changedAt, newer.id) > (h.changedAt, h.id)
                   )
                order by f.id.majorVersion, f.id.minorVersion, f.id.patchVersion
                """;

        List<IHistoryItem> items = new ArrayList<>();
        try {
            var rows = entityManager.createQuery(hql, Tuple.class)
                    .setParameter("id", id)
                    .setParameter("type", type)
                    .getResultList();

            var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");
            for (var row : rows) {
                var name = row.get("name", String.class);
                var key = row.get("versionId", SclFileId.class);
                var who = row.get("author", String.class);
                var changedAt = row.get("changedAt", OffsetDateTime.class);
                var creationDate = row.get("creationDate", LocalDateTime.class);
                var timestamp = changedAt != null ? changedAt.atZoneSameInstant(ZoneId.systemDefault()) : null;
                if (timestamp == null && creationDate != null) {
                    timestamp = creationDate.atZone(ZoneId.systemDefault());
                }
                var when = timestamp == null ? null : formatter.format(timestamp);
                var what = row.get("what", String.class);

                items.add(new HistoryItem(key.getId().toString(), name, key.version(), who, when, what));
            }
        } catch (PersistenceException exp) {
            throw new CompasSclDataServiceException(DATABASE_SELECT_ERROR_CODE,
                    "Error selecting versions from database!", exp);
        }

        return items;
    }

    /**
     * Return the latest version of a specific SCL Entry.
     *
     * @param type The type of SCL to search for the specific SCL.
     * @param id   The ID of the SCL to search for.
     * @return The SCL XML File Content that is search for.
     */
    @Transactional(SUPPORTS)
    public String findByUUID(String type, UUID id) {
        // Use the find meta info to retrieve info about the latest version.
        var metaInfo = findMetaInfoByUUID(type, id);
        // Next return the data using the meta info.
        return findByUUID(type, id, new Version(metaInfo.getVersion()));
    }

    /**
     * Return the meta info of the latest version of a specific SCL Entry.
     *
     * @param type The type of SCL to search for the specific SCL.
     * @param id   The ID of the SCL to search for.
     * @return The Meta Info of SCL Entry that is search for.
     */
    @Transactional(SUPPORTS)
    public IAbstractItem findMetaInfoByUUID(String type, UUID id) {
        var hql = """
                select f.id, f.name
                  from SclFile f
                 where f.id.id = :id
                   and f.type = :type
                   and f.isDeleted = false
                order by f.id.majorVersion desc, f.id.minorVersion desc, f.id.patchVersion desc
                """;

        try {
            var rows = entityManager.createQuery(hql, Object[].class)
                    .setParameter("id", id)
                    .setParameter("type", type)
                    .setMaxResults(1)
                    .getResultList();

            if (rows.isEmpty()) {
                throw new CompasNoDataFoundException(
                        String.format("No meta info found for type '%s' with ID '%s'", type, id));
            }

            var row = rows.get(0);
            var key = (SclFileId) row[0];
            return new SclMetaInfo(key.getId().toString(), (String) row[1], key.version());
        } catch (PersistenceException exp) {
            throw new CompasSclDataServiceException(DATABASE_SELECT_ERROR_CODE,
                    "Error select meta info from database!", exp);
        }
    }

    /**
     * Return the specific version of a specific SCL Entry.
     *
     * @param type    The type of SCL to search for the specific SCL.
     * @param id      The ID of the SCL to search for.
     * @param version The version of the SCL to search for.
     * @return The SCL XML File Content that is search for.
     */
    @Transactional(SUPPORTS)
    public String findByUUID(String type, UUID id, Version version) {
        var hql = """
                select f.sclData
                  from SclFile f
                 where f.id.id = :id
                   and f.type = :type
                   and f.id.majorVersion = :majorVersion
                   and f.id.minorVersion = :minorVersion
                   and f.id.patchVersion = :patchVersion
                   and f.isDeleted = false
                """;

        try {
            var rows = entityManager.createQuery(hql, String.class)
                    .setParameter("id", id)
                    .setParameter("type", type)
                    .setParameter("majorVersion", version.getMajorVersion())
                    .setParameter("minorVersion", version.getMinorVersion())
                    .setParameter("patchVersion", version.getPatchVersion())
                    .setMaxResults(1)
                    .getResultList();

            if (rows.isEmpty()) {
                throw new CompasNoDataFoundException(
                        String.format("No record found for type '%s' with ID '%s' and version '%s'", type, id, version));
            }

            return rows.get(0);
        } catch (PersistenceException exp) {
            throw new CompasSclDataServiceException(DATABASE_SELECT_ERROR_CODE,
                    "Error select scl data from database!", exp);
        }
    }

    /**
     * Check whether the name is used by the latest non-deleted version of any SCL file of the given type.
     *
     * @param type The type of SCL to search for the specific SCL.
     * @param name The name of the SCL used for checking duplicates.
     * @return True if name is already used by another SCL File of the same File type, otherwise false.
     */
    @Transactional(SUPPORTS)
    public boolean hasDuplicateSclName(String type, String name) {
        var hql = """
                select f.name
                  from SclFile f
                 where f.type = :type
                   and f.isDeleted = false
                   and not exists (
                     select 1
                       from SclFile newer
                      where newer.id.id = f.id.id
                        and newer.type = f.type
                        and newer.isDeleted = false
                        and (newer.id.majorVersion, newer.id.minorVersion, newer.id.patchVersion)
                              > (f.id.majorVersion, f.id.minorVersion, f.id.patchVersion)
                   )
                """;
        try {
            return entityManager.createQuery(hql, String.class)
                    .setParameter("type", type)
                    .getResultList()
                    .contains(name);
        } catch (PersistenceException exp) {
            throw new CompasSclDataServiceException(DATABASE_SELECT_ERROR_CODE,
                    "Error selecting latest versions from database!", exp);
        }
    }

    /**
     * Create a new entry for the passed UUID with the version number passed.
     * <p>
     * For a complete new entry the service layer will create a new UUID and set the version to 1.0.0.
     * When a entry is updated the service layer will increase the version and always create a new entry
     * in the repository.
     *
     * @param type    The type of SCL to store it in.
     * @param id      The ID of the new entry to be created.
     * @param name    The name of the SCL to be stored.
     * @param scl     The SCL XML File content to store.
     * @param version The version of the new entry to be created.
     * @param who     The user that created the new entry.
     * @param labels  The list of Labels extracted from the SCL XML File.
     */
    @Transactional(REQUIRED)
    public void create(String type, UUID id, String name, String scl, Version version, String who, List<String> labels) {
        try {
            var key = new SclFileId();
            key.setId(id);
            key.setMajorVersion((short) version.getMajorVersion());
            key.setMinorVersion((short) version.getMinorVersion());
            key.setPatchVersion((short) version.getPatchVersion());

            var file = new SclFile();
            file.setId(key);
            file.setType(type);
            file.setName(name);
            file.setCreatedBy(who);
            file.setSclData(scl);
            if (labels != null) {
                labels.stream().filter(Objects::nonNull).forEach(file.getLabels()::add);
            }

            entityManager.persist(file);
            entityManager.flush();
        } catch (PersistenceException exp) {
            throw new CompasSclDataServiceException(DATABASE_INSERT_ERROR_CODE,
                    "Error adding SCL to database!", exp);
        }
    }

    /**
     * Delete all versions for a specific SCL File using its ID.
     *
     * @param type The type of SCL where to find the SCL File
     * @param id   The ID of the SCL File to delete.
     */
    @Transactional(REQUIRED)
    public void delete(String type, UUID id) {
        var hql = """
                 from SclFile f
                where f.id.id = :id
                  and f.type = :type
                """;

        try {
            // Flush queued history writes before database cascades remove their SCL parent.
            entityManager.flush();
            entityManager.createQuery(hql, SclFile.class)
                    .setParameter("id", id)
                    .setParameter("type", type)
                    .getResultList()
                    .forEach(this::delete);
            entityManager.flush();
        } catch (PersistenceException exp) {
            throw new CompasSclDataServiceException(DATABASE_DELETE_ERROR_CODE,
                    "Error removing SCL from database!", exp);
        }
    }

    /**
     * Delete passed versions for a specific SCL File using its ID.
     *
     * @param type    The type of SCL where to find the SCL File
     * @param id      The ID of the SCL File to delete.
     * @param version The version of that SCL File to delete.
     */
    @Transactional(REQUIRED)
    public void delete(String type, UUID id, Version version) {
        var hql = """
                 from SclFile f
                where f.id.id = :id
                  and f.type = :type
                  and f.id.majorVersion = :majorVersion
                  and f.id.minorVersion = :minorVersion
                  and f.id.patchVersion = :patchVersion
                """;

        try {
            // Flush queued history writes before database cascades remove their SCL parent.
            entityManager.flush();
            entityManager.createQuery(hql, SclFile.class)
                    .setParameter("id", id)
                    .setParameter("type", type)
                    .setParameter("majorVersion", version.getMajorVersion())
                    .setParameter("minorVersion", version.getMinorVersion())
                    .setParameter("patchVersion", version.getPatchVersion())
                    .getResultList()
                    .forEach(this::delete);
            entityManager.flush();
        } catch (PersistenceException exp) {
            throw new CompasSclDataServiceException(DATABASE_DELETE_ERROR_CODE,
                    "Error removing SCL (version) from database!", exp);
        }
    }

    protected void delete(SclFile file) {
        var hql = """
                 from HistorizedSclFile h
                where h.sclFile = :file
                """;

        // Keep managed history entries consistent with the database's delete cascade.
        entityManager.createQuery(hql, HistorizedSclFile.class)
                .setParameter("file", file)
                .getResultList()
                .forEach(entityManager::remove);
        entityManager.remove(file);
    }
}
