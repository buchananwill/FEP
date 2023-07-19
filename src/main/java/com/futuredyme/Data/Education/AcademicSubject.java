package com.futuredyme.Data.Education;

public record AcademicSubject(String subjectName) {
    public AcademicSubject {
        if (subjectName == null || subjectName.isBlank()) {
            throw new IllegalArgumentException("Subject name must not be blank");
        }
    }

    @Override
    public String toString() {
        return this.subjectName;
    }
}
