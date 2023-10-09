package com.futuredyme.Data.Specific.Education;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class CurriculumKey implements Serializable {
    @Column(name = "academic_subject_id", columnDefinition = "UUID")
    private UUID academicSubjectId;

    @Column(name = "academic_level_rank")
    private int academicLevelRank;

    public CurriculumKey() {
    }

    public int getAcademicLevelRank() {
        return academicLevelRank;
    }

    public void setAcademicLevelRank(int academicLevelRank) {
        this.academicLevelRank = academicLevelRank;
    }

    public UUID getAcademicSubjectId() {
        return academicSubjectId;
    }

    public void setAcademicSubjectId(UUID academicSubjectId) {
        this.academicSubjectId = academicSubjectId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CurriculumKey that)) return false;
        return academicLevelRank == that.academicLevelRank && Objects.equals(academicSubjectId, that.academicSubjectId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(academicSubjectId, academicLevelRank);
    }
}
