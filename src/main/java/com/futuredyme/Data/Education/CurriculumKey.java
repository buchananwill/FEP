package com.futuredyme.Data.Education;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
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
}
