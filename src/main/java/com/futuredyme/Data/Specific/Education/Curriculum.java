package com.futuredyme.Data.Specific.Education;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public final class Curriculum {

    String curriculumDescription;
    @GeneratedValue
    @EmbeddedId
    private CurriculumKey curriculumKey = new CurriculumKey();

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @MapsId("academicSubjectId")
    @JoinColumn(name = "academic_subject_id")
    private AcademicSubject academicSubject;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @MapsId("academicLevelRank")
    @JoinColumn(name = "academic_level_rank")
    private AcademicLevel academicLevel;

    public Curriculum(AcademicSubject academicSubject, AcademicLevel academicLevel) {
        if (academicSubject == null || academicLevel == null) {
            throw new IllegalArgumentException("Subject and Level must be provided.");
        }
        this.academicSubject = academicSubject;
        this.academicLevel = academicLevel;
    }

    public Curriculum() {
    }

    public String getCurriculumDescription() {
        return curriculumDescription;
    }

    public void setCurriculumDescription(String curriculumDescription) {
        this.curriculumDescription = curriculumDescription;
    }

    public AcademicSubject getAcademicSubject() {
        return academicSubject;
    }

    public void setAcademicSubject(AcademicSubject academicSubject) {
        this.academicSubject = academicSubject;
    }

    public AcademicLevel getAcademicLevel() {
        return academicLevel;
    }

    public void setAcademicLevel(AcademicLevel academicLevel) {
        this.academicLevel = academicLevel;
    }



    public AcademicLevel academicLevel() {
        return academicLevel;
    }

    @Override
    public int hashCode() {
        return Objects.hash(academicSubject, academicLevel);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Curriculum) obj;
        return Objects.equals(this.academicSubject, that.academicSubject) &&
                Objects.equals(this.academicLevel, that.academicLevel);
    }

    @PrePersist
    private void generateCurriculumDescription() {
        setCurriculumDescription(this.toString());
    }

    @Override
    public String toString() {
        return academicLevel.toString() + " " + academicSubject.toString();
    }

    public CurriculumKey getCurriculumKey() {
        return curriculumKey;
    }

    public void setCurriculumKey(CurriculumKey curriculumKey) {
        this.curriculumKey = curriculumKey;
    }
}
