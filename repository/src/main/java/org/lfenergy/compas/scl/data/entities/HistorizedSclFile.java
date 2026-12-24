// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "historized_scl_file")
public class HistorizedSclFile {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    /**
     * The location this resource is assigned to. May be {@code null} if unassigned.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    /**
     * The referenced {@code scl_file} entry, eagerly fetched.
     * {@code name}, {@code type}, and version components are read from this relationship.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumns({
        @JoinColumn(name = "scl_file_id",             referencedColumnName = "id"),
        @JoinColumn(name = "scl_file_major_version",  referencedColumnName = "major_version"),
        @JoinColumn(name = "scl_file_minor_version",  referencedColumnName = "minor_version"),
        @JoinColumn(name = "scl_file_patch_version",  referencedColumnName = "patch_version")
    })
    private SclFile sclFile;

    @Column(name = "content_type", nullable = false)
    private String contentType;

    @Column(nullable = false)
    private String filename;

    @Column(columnDefinition = "text")
    private String comment;

    @CreationTimestamp
    @Column(name = "changed_at", nullable = false) // duplicated from scl_file created_at but this timestamp contains timezone
    private OffsetDateTime changedAt;

    @Column(nullable = false)
    private boolean archived = false;

    @Column(nullable = false)
    private boolean available = true;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public SclFile getSclFile() {
        return sclFile;
    }

    public void setSclFile(SclFile sclFile) {
        this.sclFile = sclFile;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public OffsetDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(OffsetDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        HistorizedSclFile that = (HistorizedSclFile) o;
        return archived == that.archived
                && available == that.available
                && Objects.equals(id, that.id)
                && Objects.equals(sclFile, that.sclFile)
                && Objects.equals(contentType, that.contentType)
                && Objects.equals(filename, that.filename)
                && Objects.equals(changedAt, that.changedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sclFile, contentType, filename, changedAt, archived, available);
    }
}
