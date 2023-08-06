package com.futuredyme.Data.Education;

public record Curriculum(AcademicSubject academicSubject, AcademicLevel academicLevel) {
    public Curriculum {
        if (academicSubject == null || academicLevel == null) {
            throw new IllegalArgumentException("Subject and Level must be provided.");
        }
    }


    @Override
    public String toString() {
        return academicLevel.toString() + " " + academicSubject.toString();
    }
}
