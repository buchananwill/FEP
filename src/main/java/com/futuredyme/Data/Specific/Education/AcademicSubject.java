package com.futuredyme.Data.Specific.Education;

import jakarta.persistence.*;

import java.util.Objects;
import java.util.UUID;

@Entity
public final class AcademicSubject {
    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID academicSubjectId;
    private String subjectName;


    public AcademicSubject(String subjectName) {
        if (subjectName == null || subjectName.isBlank()) {
            throw new IllegalArgumentException("Subject name must not be blank");
        }
        this.subjectName = subjectName;
    }

    public AcademicSubject() {
    }

    public UUID getAcademicSubjectId() {
        return academicSubjectId;
    }

    public void setAcademicSubjectId(UUID subjectId) {
        this.academicSubjectId = subjectId;
    }

    @PrePersist
    public void generateUUID() {
        if (academicSubjectId == null) {
            academicSubjectId = UUID.randomUUID();
        }
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String subjectName() {
        return subjectName;
    }

    @Override
    public int hashCode() {
        return Objects.hash(subjectName);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (AcademicSubject) obj;
        return Objects.equals(this.subjectName, that.subjectName);
    }

    @Override
    public String toString() {
        return this.subjectName;
    }

}
