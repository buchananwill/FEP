package com.futuredyme.Data.Specific.Education;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.util.Objects;

@Entity
public final class AcademicLevel implements Comparable<AcademicLevel> {
    private String description;

    /** This corresponds directly to a school year, e.g. Year 13 = 13
     * */
    @Id
    private int academicLevelId;

    public AcademicLevel(String description, int academicLevelId) {
        setDescription(description);
        setAcademicLevelId(academicLevelId);
    }

    public AcademicLevel() {
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getAcademicLevelId() {
        return academicLevelId;
    }

    public void setAcademicLevelId(int rank) {
        this.academicLevelId = rank;
    }

    @Override
    public int compareTo(AcademicLevel other) {
        return Integer.compare(this.academicLevelId, other.academicLevelId);
    }

    public String description() {
        return description;
    }

    @Override
    public int hashCode() {
        return Objects.hash(description, academicLevelId);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (AcademicLevel) obj;
        return Objects.equals(this.description, that.description) &&
                this.academicLevelId == that.academicLevelId;
    }

    @Override
    public String toString() {
        return this.description;
    }


}
