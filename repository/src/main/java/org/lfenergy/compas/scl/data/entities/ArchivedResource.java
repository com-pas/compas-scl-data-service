// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.entities;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "archived_resource")
public class ArchivedResource {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "resource_id")
    private UUID resourceId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 50)
    private String version;

    @Column(name = "location_id")
    private String locationId;

    @Column
    private String location;

    @Column(columnDefinition = "text")
    private String note;

    @Column(nullable = false)
    private String author;

    @Column
    private String approver;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    @Column(length = 50)
    private String voltage;

    @Column(name = "modified_at", nullable = false)
    private OffsetDateTime modifiedAt;

    @Column(name = "archived_at", nullable = false)
    private OffsetDateTime archivedAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "archived_resource_tag",
            joinColumns = @JoinColumn(name = "archived_resource_id")
    )
    private List<ResourceTag> fields = new ArrayList<>();

    @Column(name = "archiving_comment", columnDefinition = "text")
    private String archivingComment;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getResourceId() {
        return resourceId;
    }

    public void setResourceId(UUID resourceId) {
        this.resourceId = resourceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getApprover() {
        return approver;
    }

    public void setApprover(String approver) {
        this.approver = approver;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getVoltage() {
        return voltage;
    }

    public void setVoltage(String voltage) {
        this.voltage = voltage;
    }

    public OffsetDateTime getModifiedAt() {
        return modifiedAt;
    }

    public void setModifiedAt(OffsetDateTime modifiedAt) {
        this.modifiedAt = modifiedAt;
    }

    public OffsetDateTime getArchivedAt() {
        return archivedAt;
    }

    public void setArchivedAt(OffsetDateTime archivedAt) {
        this.archivedAt = archivedAt;
    }

    public List<ResourceTag> getFields() {
        return fields;
    }

    public void setFields(List<ResourceTag> fields) {
        this.fields = fields;
    }

    public String getArchivingComment() {
        return archivingComment;
    }

    public void setArchivingComment(String archivingComment) {
        this.archivingComment = archivingComment;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ArchivedResource that = (ArchivedResource) o;
        return Objects.equals(id, that.id)
                && Objects.equals(name, that.name)
                && Objects.equals(version, that.version)
                && Objects.equals(locationId, that.locationId)
                && Objects.equals(location, that.location)
                && Objects.equals(note, that.note)
                && Objects.equals(author, that.author)
                && Objects.equals(approver, that.approver)
                && Objects.equals(type, that.type)
                && Objects.equals(contentType, that.contentType)
                && Objects.equals(voltage, that.voltage)
                && Objects.equals(modifiedAt, that.modifiedAt)
                && Objects.equals(archivedAt, that.archivedAt)
                && Objects.equals(fields, that.fields)
                && Objects.equals(archivingComment, that.archivingComment);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, version, locationId, location, note, author, approver, type, contentType, voltage, modifiedAt, archivedAt, fields, archivingComment);
    }
}
