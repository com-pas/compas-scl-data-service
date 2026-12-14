// SPDX-FileCopyrightText: 2026 BearingPoint GmbH
//
// SPDX-License-Identifier: Apache-2.0
package org.lfenergy.compas.scl.data.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class SclFileId implements Serializable {

    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "major_version", nullable = false)
    private short majorVersion;

    @Column(name = "minor_version", nullable = false)
    private short minorVersion;

    @Column(name = "patch_version", nullable = false)
    private short patchVersion;

    /**
     * Returns the version as a "major.minor.patch" string.
     */
    public String version() {
        return majorVersion + "." + minorVersion + "." + patchVersion;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public short getMajorVersion() {
        return majorVersion;
    }

    public void setMajorVersion(short majorVersion) {
        this.majorVersion = majorVersion;
    }

    public short getMinorVersion() {
        return minorVersion;
    }

    public void setMinorVersion(short minorVersion) {
        this.minorVersion = minorVersion;
    }

    public short getPatchVersion() {
        return patchVersion;
    }

    public void setPatchVersion(short patchVersion) {
        this.patchVersion = patchVersion;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SclFileId other = (SclFileId) o;
        return majorVersion == other.majorVersion
                && minorVersion == other.minorVersion
                && patchVersion == other.patchVersion
                && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, majorVersion, minorVersion, patchVersion);
    }
}
