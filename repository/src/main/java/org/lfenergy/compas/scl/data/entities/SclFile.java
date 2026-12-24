// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.entities;

import jakarta.persistence.Basic;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.Generated;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * JPA entity mapping the {@code scl_file} table, including lazy XML content and labels.
 * Also accessed via the eager {@code @ManyToOne} relationship on {@link HistorizedSclFile}.
 */
@Entity
@Table(name = "scl_file")
public class SclFile {

    @EmbeddedId
    private SclFileId id;

    private String name;

    private String type;

    @Basic(fetch = FetchType.LAZY)
    @Column(name = "scl_data", columnDefinition = "text", nullable = false)
    private String sclData;

    @ElementCollection
    @CollectionTable(name = "scl_label", joinColumns = {
            @JoinColumn(name = "scl_id", referencedColumnName = "id"),
            @JoinColumn(name = "major_version", referencedColumnName = "major_version"),
            @JoinColumn(name = "minor_version", referencedColumnName = "minor_version"),
            @JoinColumn(name = "patch_version", referencedColumnName = "patch_version")
    })
    @Column(name = "label_value", nullable = false)
    private Set<String> labels = new HashSet<>();

    @Column(name = "is_deleted")
    private boolean isDeleted;

    @Column(name = "created_by")
    private String createdBy;

    @Generated
    @Column(name = "creation_date", insertable = false, updatable = false)
    private LocalDateTime creationDate;

    public SclFileId getId() {
        return id;
    }

    public void setId(SclFileId id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSclData() {
        return sclData;
    }

    public void setSclData(String sclData) {
        this.sclData = sclData;
    }

    public Set<String> getLabels() {
        return labels;
    }

    public void setLabels(Set<String> labels) {
        this.labels = labels;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        this.isDeleted = deleted;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SclFile other = (SclFile) o;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
