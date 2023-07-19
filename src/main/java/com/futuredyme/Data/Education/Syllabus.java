package com.futuredyme.Data.Education;

import java.util.List;

public record Syllabus(Curriculum curriculum, List<String> courseMaterials) {
    public Syllabus {
        if (curriculum == null || courseMaterials == null) {
            throw new IllegalArgumentException("Curriculum and Course Materials must be provided.");
        }
    }

    @Override
    public String toString() {
        return "Syllabus for " + curriculum.toString() + " with course materials: " + courseMaterials.toString();
    }
}
