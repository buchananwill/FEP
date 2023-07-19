package com.futuredyme.Data.Education;

public record Curriculum(AcademicSubject academicSubject, Level level) {
    public Curriculum {
        if (academicSubject == null || level == null) {
            throw new IllegalArgumentException("Subject and Level must be provided.");
        }
    }


    @Override
    public String toString() {
        return level.toString() + " " + academicSubject.toString();
    }
}
